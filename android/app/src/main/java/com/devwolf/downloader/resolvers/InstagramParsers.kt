package com.devwolf.downloader.resolvers

import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.net.URI

data class InstagramParsedMedia(
    val shortcode: String?,
    val mediaId: String? = null,
    val title: String? = null,
    val author: String? = null,
    val items: List<ResolvedMediaItem>,
    val isPrivate: Boolean = false,
)

data class InstagramPageContext(
    val mediaId: String? = null,
    val csrfToken: String? = null,
    val lsdToken: String? = null,
    val igAppId: String? = null,
)

/**
 * Pure Kotlin/Jsoup/org.json parsers for Instagram public embed pages, web HTML JSON blocks,
 * LD+JSON metadata, and authorized web API JSON payloads.
 */
object InstagramParsers {

    /** Structural signals only. No response values, URLs, identifiers or arbitrary keys are returned. */
    internal fun describeResponseStructure(body: String): String {
        val trimmed = body.trimStart()
        val format = when {
            trimmed.isEmpty() -> "empty"
            trimmed.startsWith("{") -> "json_object"
            trimmed.startsWith("[") -> "json_array"
            trimmed.startsWith("<") -> "html"
            else -> "other"
        }
        val fields = listOf(
            "items", "image_versions2", "candidates", "carousel_media", "video_versions",
            "display_url", "xig_polaris_media", "shortcode_media", "errors", "message",
        )
        val present = fields.filter { field ->
            Regex("[\"']" + Regex.escape(field) + "[\"']\\s*:").containsMatchIn(body)
        }
        val htmlMarkers = if (format == "html") listOf(
            "og_image" to Regex("<meta\\b[^>]*(?:property|name)\\s*=\\s*[\"']og:image[\"']", RegexOption.IGNORE_CASE),
            "login_form" to Regex("<form\\b[^>]*login", RegexOption.IGNORE_CASE),
            "json_script" to Regex("<script\\b[^>]*application/json", RegexOption.IGNORE_CASE),
        ).filter { it.second.containsMatchIn(body) }.map { it.first } else emptyList()
        return "format=$format; fields=${(present + htmlMarkers).joinToString(",").ifEmpty { "none" }}"
    }

    fun parseEmbedCaptionedHtml(
        html: String,
        shortcode: String,
        allowImageFallback: Boolean = true,
    ): InstagramParsedMedia? {
        if (html.isBlank()) return null
        val doc = Jsoup.parse(html)

        // 1. Look for contextJSON or gql_data inside <script> tags
        for (script in doc.select("script")) {
            val data = script.data()
            if (data.isBlank()) continue

            extractBalancedJsonAfterKey(data, "\"gql_data\"")?.let { gqlObj ->
                val mediaObj = gqlObj.optJSONObject("shortcode_media") ?: gqlObj
                parseGraphqlMediaNode(mediaObj, shortcode)?.let { return it }
            }

            extractBalancedJsonAfterKey(data, "\"contextJSON\"")?.let { ctxObj ->
                parseContextJsonObject(ctxObj, shortcode)?.let { return it }
            }

            if (data.contains("contextJSON") && data.contains("\\\"")) {
                extractEscapedContextJson(data)?.let { ctxObj ->
                    parseContextJsonObject(ctxObj, shortcode)?.let { return it }
                }
            }

            val trimmed = data.trim()
            if ((trimmed.startsWith("{") || trimmed.startsWith("[")) && (
                    trimmed.contains("xdt_api__v1__media__shortcode__web_info") ||
                        trimmed.contains("xdt_shortcode_media") ||
                        trimmed.contains("shortcode_media") ||
                        trimmed.contains("carousel_media") ||
                        trimmed.contains("video_versions") ||
                        trimmed.contains("image_versions2")
                    )
            ) {
                parseJsonRoot(trimmed)?.let { root ->
                    findBestMediaInJson(root, shortcode)?.let { return it }
                }
            }
        }

        // 2. Fallback to Embed DOM elements (EmbeddedMediaVideo / EmbeddedMediaImage) & OG meta
        return parseEmbedDomFallback(doc, shortcode, html, allowImageFallback)
    }

    fun parseWebPageHtml(
        html: String,
        shortcode: String,
        allowOgImageFallback: Boolean = true,
    ): InstagramParsedMedia? {
        if (html.isBlank()) return null
        val doc = Jsoup.parse(html)

        val fallbackJsonScripts = mutableListOf<String>()

        // 1. Modern JSON script blocks (<script type="application/json">)
        for (script in doc.select("script[type=application/json], script")) {
            val raw = script.data().trim()
            if (raw.isEmpty()) continue

            if (raw.startsWith("{") || raw.startsWith("[")) {
                if (raw.contains("xdt_api__v1__media__shortcode__web_info") ||
                    raw.contains("xdt_api__v1__media__") ||
                    raw.contains("xig_polaris_media") ||
                    raw.contains("xdt_api__v1__clips__clips_on_logged_out_connection_v2") ||
                    raw.contains("fetch__XDTMediaDict") ||
                    raw.contains("xdt_shortcode_media") ||
                    raw.contains("shortcode_media") ||
                    raw.contains("carousel_media") ||
                    raw.contains("video_versions")
                ) {
                    parseJsonRoot(raw)?.let { root ->
                        findBestMediaInJson(root, shortcode)?.let { return it }
                    }
                } else if (raw.contains("image_versions2") ||
                    raw.contains("display_resources") ||
                    raw.contains("display_url") ||
                    raw.contains("\"items\"")
                ) {
                    fallbackJsonScripts.add(raw)
                }
            }

            // 2. Legacy window._sharedData = {...};
            if (raw.contains("_sharedData")) {
                extractAssignedJson(raw, "_sharedData")?.let { shared ->
                    findBestMediaInJson(shared, shortcode)?.let { return it }
                }
            }

            // 3. Legacy window.__additionalDataLoaded('...', {...});
            if (raw.contains("__additionalDataLoaded")) {
                extractAdditionalDataJson(raw)?.let { addObj ->
                    findBestMediaInJson(addObj, shortcode)?.let { return it }
                }
            }
        }

        // Secondary JSON pass for single-photo payloads without video_versions/carousel_media;
        // prioritize blocks mentioning the requested shortcode.
        if (fallbackJsonScripts.isNotEmpty()) {
            val ordered = fallbackJsonScripts.sortedByDescending { it.contains(shortcode) }
            for (raw in ordered) {
                parseJsonRoot(raw)?.let { root ->
                    findBestMediaInJson(root, shortcode)?.let { return it }
                }
            }
        }

        // 4. Structured application/ld+json
        for (ldScript in doc.select("script[type=application/ld+json]")) {
            val raw = ldScript.data().trim()
            if (raw.isEmpty()) continue
            parseLdJson(raw, shortcode)?.let { return it }
        }

        // 5. OpenGraph meta fallback (only when an actual video/image media URL is present)
        return parseOpenGraphFallback(doc, shortcode, allowOgImageFallback, html)
    }

    internal fun parseOpenGraphFromHtml(html: String, shortcode: String): InstagramParsedMedia? {
        if (html.isBlank()) return null
        val doc = Jsoup.parse(html)
        return parseOpenGraphFallback(doc, shortcode, allowOgImageFallback = true, rawHtml = html)
    }

    fun parseApiMediaJson(
        jsonText: String,
        shortcode: String,
    ): InstagramParsedMedia? {
        if (jsonText.isBlank()) return null
        val root = parseJsonRoot(jsonText) ?: return null
        return findBestMediaInJson(root, shortcode)
    }

    private fun parseJsonRoot(raw: String): Any? {
        var trimmed = raw.trim()
        if (trimmed.startsWith("for (;;);")) {
            trimmed = trimmed.removePrefix("for (;;);").trimStart()
        }
        return try {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed)
                trimmed.startsWith("[") -> JSONArray(trimmed)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun extractPageContext(html: String): InstagramPageContext {
        if (html.isBlank()) return InstagramPageContext()
        var mediaId = Regex(""""(?:media_id|pk)"\s*:\s*"(\d{10,25})"""")
            .find(html)?.groupValues?.get(1)
        if (mediaId == null && (html.contains("al:ios:url", ignoreCase = true) || html.contains("al:android:url", ignoreCase = true))) {
            val doc = Jsoup.parse(html)
            for (meta in doc.select("meta[property=al:ios:url], meta[property=al:android:url]")) {
                val content = meta.attr("content")
                val matched = Regex("""media\?id=(\d{5,25})""", RegexOption.IGNORE_CASE)
                    .find(content)?.groupValues?.get(1)
                if (matched != null) {
                    mediaId = matched
                    break
                }
            }
        }
        val csrfToken = Regex(""""csrf_token"\s*:\s*"([A-Za-z0-9_-]{8,128})"""")
            .find(html)?.groupValues?.get(1)
        val lsdToken = Regex(""""LSD"\s*,\s*\[\]\s*,\s*\{\s*"token"\s*:\s*"([^"]+)"""")
            .find(html)?.groupValues?.get(1)
            ?: Regex(""""lsd"\s*:\s*"([^"]+)"""").find(html)?.groupValues?.get(1)
        val igAppId = Regex(""""X-IG-App-ID"\s*:\s*"(\d{10,25})"""")
            .find(html)?.groupValues?.get(1)

        return InstagramPageContext(
            mediaId = mediaId,
            csrfToken = csrfToken,
            lsdToken = lsdToken,
            igAppId = igAppId,
        )
    }

    /**
     * Classifies Instagram HTTP / HTML errors accurately without falsely attributing
     * Polaris <script> bootloader strings or parser misses to CAPTCHA_REQUIRED or PRIVATE_MEDIA.
     */
    fun classifyFailure(
        statusCode: Int,
        finalUrl: String,
        body: String,
        hasSessionCookie: Boolean,
    ): DevwolfErrorCode {
        val trimmedBody = body.trim()
        val lowerUrl = finalUrl.lowercase()
        val urlPath = try {
            URI(finalUrl).path.orEmpty().lowercase()
        } catch (_: Exception) {
            lowerUrl
        }

        val isJsonPayload = trimmedBody.startsWith("{")
        val jsonObj = if (isJsonPayload) {
            try {
                JSONObject(trimmedBody)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val visibleDomText: String
        val hasCaptchaFormOrWidget: Boolean
        if (!isJsonPayload && trimmedBody.isNotEmpty()) {
            val doc = Jsoup.parse(body)
            hasCaptchaFormOrWidget = doc.select("form[action]").any { form ->
                val action = form.attr("action").lowercase()
                action.contains("/challenge") || action.contains("/checkpoint") || action.contains("captcha")
            } || doc.select(
                "iframe[src*=recaptcha], iframe[src*=hcaptcha], iframe[src*=arkose], .g-recaptcha, .h-captcha",
            ).isNotEmpty()
            doc.select("script, style, noscript, meta, link").remove()
            visibleDomText = doc.text().lowercase()
        } else {
            hasCaptchaFormOrWidget = false
            visibleDomText = ""
        }

        val jsonMessage = (
            jsonObj?.optString("message")?.takeIf { it.isNotBlank() }
                ?: jsonObj?.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
            ).orEmpty().trim().lowercase()
        val lowerJsonText = if (jsonObj != null) trimmedBody.lowercase() else ""

        if (statusCode == 429 ||
            jsonMessage.contains("rate limit") ||
            jsonMessage.contains("please wait a few minutes") ||
            jsonMessage.contains("too many requests") ||
            visibleDomText.contains("please wait a few minutes before you try again") ||
            visibleDomText.contains("too many requests")
        ) {
            return DevwolfErrorCode.RATE_LIMITED
        }

        val challengeUrlRedirect = urlPath.contains("/challenge/") ||
            urlPath.endsWith("/challenge") ||
            urlPath.contains("/checkpoint/") ||
            urlPath.endsWith("/checkpoint")
        val jsonChallenge = jsonObj != null && (
            jsonMessage == "challenge_required" ||
                jsonMessage == "checkpoint_required" ||
                jsonObj.optJSONObject("challenge") != null ||
                jsonObj.optString("challenge_url").isNotBlank()
            )
        val domChallenge = hasCaptchaFormOrWidget ||
            visibleDomText.contains("verify you are human") ||
            visibleDomText.contains("confirm you're human") ||
            visibleDomText.contains("confirm you are human") ||
            visibleDomText.contains("help us confirm it's you") ||
            visibleDomText.contains("confirme que você é humano") ||
            visibleDomText.contains("não sou um robô") ||
            visibleDomText.contains("security check") ||
            visibleDomText.contains("challenge_required") ||
            visibleDomText.contains("checkpoint_required") ||
            visibleDomText.contains("captcha")

        if (challengeUrlRedirect || jsonChallenge || domChallenge) {
            return DevwolfErrorCode.CAPTCHA_REQUIRED
        }

        if (statusCode == 404 ||
            statusCode == 410 ||
            visibleDomText.contains("sorry, this page isn't available") ||
            visibleDomText.contains("the link you followed may be broken") ||
            visibleDomText.contains("post isn't available") ||
            visibleDomText.contains("this content isn't available right now") ||
            visibleDomText.contains("esta página não está disponível") ||
            jsonMessage.contains("media not found") ||
            visibleDomText.contains("media not found")
        ) {
            return DevwolfErrorCode.MEDIA_UNAVAILABLE
        }

        // Explicit private account / private post indicators in JSON or visible DOM notice
        val jsonIsPrivate = jsonObj != null && (
            Regex(""""is_private"\s*:\s*true""").containsMatchIn(lowerJsonText) ||
                jsonMessage.contains("this account is private") ||
                jsonMessage.contains("private account")
            )
        val domIsPrivate = visibleDomText.contains("this account is private") ||
            visibleDomText.contains("esta conta é privada") ||
            visibleDomText.contains("conta privada") ||
            visibleDomText.contains("follow this account to see their photos and videos")
        if (jsonIsPrivate || domIsPrivate) {
            return DevwolfErrorCode.PRIVATE_MEDIA
        }

        val jsonLoginRequired = jsonObj != null && (
            jsonObj.optBoolean("require_login", false) ||
                jsonMessage == "login_required" ||
                jsonMessage.contains("login_required")
            )
        val loginWall = urlPath.contains("/accounts/login") ||
            statusCode == 401 ||
            jsonLoginRequired ||
            visibleDomText.contains("log in to see photos and videos") ||
            visibleDomText.contains("entre para ver fotos e vídeos")
        if (loginWall) {
            return if (hasSessionCookie) DevwolfErrorCode.AUTH_REQUIRED else DevwolfErrorCode.AUTH_REQUIRED
        }

        if (statusCode in 500..599) {
            return DevwolfErrorCode.NETWORK_ERROR
        }

        return DevwolfErrorCode.EXTRACTION_FAILED
    }

    private fun parseContextJsonObject(ctxObj: JSONObject, shortcode: String): InstagramParsedMedia? {
        val contextNested = ctxObj.optJSONObject("context") ?: ctxObj
        val gql = contextNested.optJSONObject("gql_data")
            ?: ctxObj.optJSONObject("gql_data")
        if (gql != null) {
            val media = gql.optJSONObject("shortcode_media") ?: gql
            parseGraphqlMediaNode(media, shortcode)?.let { return it }
        }
        val mediaDirect = contextNested.optJSONObject("media") ?: ctxObj.optJSONObject("media")
        if (mediaDirect != null) {
            parseGraphqlMediaNode(mediaDirect, shortcode)?.let { return it }
            parseXdtMediaDict(mediaDirect, shortcode)?.let { return it }
        }
        return findBestMediaInJson(ctxObj, shortcode)
    }

    private fun parseEmbedDomFallback(
        doc: Document,
        shortcode: String,
        rawHtml: String,
        allowImageFallback: Boolean,
    ): InstagramParsedMedia? {
        val items = mutableListOf<ResolvedMediaItem>()
        val author = doc.selectFirst(".UsernameText, a.Username")?.text()?.trim()?.takeIf { it.isNotBlank() }
        val caption = doc.selectFirst(".Caption")?.ownText()?.trim()?.takeIf { it.isNotBlank() }

        val videoEl = doc.selectFirst("video.EmbeddedMediaVideo, video[src], video source[src]")
        val videoSrc = videoEl?.attr("src")?.takeIf { it.startsWith("http") }
            ?: doc.selectFirst("meta[property=og:video:secure_url], meta[property=og:video], meta[name=og:video]")
                ?.attr("content")?.takeIf { it.startsWith("http") }

        if (videoSrc != null) {
            items.add(
                buildItem(
                    index = 1,
                    id = "${shortcode}_1",
                    type = MediaItemType.VIDEO,
                    url = videoSrc,
                    shortcode = shortcode,
                    mimeType = "video/mp4",
                ),
            )
        } else if (allowImageFallback && !hasVideoIndicators(doc, rawHtml)) {
            val imgUrl = findEmbedImageCandidate(doc)
                ?: extractOpenGraphImageUrl(doc)
            if (imgUrl != null) {
                items.add(
                    buildItem(
                        index = 1,
                        id = "${shortcode}_1",
                        type = MediaItemType.IMAGE,
                        url = imgUrl,
                        shortcode = shortcode,
                        mimeType = guessImageMime(imgUrl),
                    ),
                )
            }
        }

        if (items.isEmpty()) return null
        return InstagramParsedMedia(
            shortcode = shortcode,
            title = caption,
            author = author,
            items = items,
        )
    }

    private fun findEmbedImageCandidate(doc: Document): String? {
        val primaryEls = doc.select(
            "img.EmbeddedMediaImage, .Embed img, .EmbeddedMedia img, .EmbedFrame img, .Content img",
        )
        for (el in primaryEls) {
            if (isAvatarOrChromeImageElement(el)) continue
            val candidate = extractBestImgElementUrl(el) ?: continue
            if (!isInstagramPlaceholderOrAvatarUrl(candidate)) return candidate
        }
        for (el in doc.select("img")) {
            if (isAvatarOrChromeImageElement(el)) continue
            val candidate = extractBestImgElementUrl(el) ?: continue
            if (isInstagramPlaceholderOrAvatarUrl(candidate)) continue
            val lower = candidate.lowercase()
            if (lower.contains("scontent") || lower.contains("cdninstagram") || lower.contains("fbcdn")) {
                return candidate
            }
        }
        return null
    }

    private fun isAvatarOrChromeImageElement(el: org.jsoup.nodes.Element): Boolean {
        if (el.closest(".Header, .Avatar, .ProfilePicture, .Footer, .Feedback") != null) return true
        val cls = el.className().lowercase()
        val alt = el.attr("alt").lowercase()
        return cls.contains("avatar") || cls.contains("profile") || alt.contains("profile picture") || alt.contains("foto do perfil")
    }

    private fun extractBestImgElementUrl(el: org.jsoup.nodes.Element): String? {
        val srcset = el.attr("srcset").ifBlank { el.attr("srcSet") }
        if (srcset.isNotBlank()) {
            pickBestSrcsetUrl(srcset)?.let { return it }
        }
        return el.attr("data-src").trim().takeIf { it.startsWith("http") }
            ?: el.attr("src").trim().takeIf { it.startsWith("http") }
    }

    private fun pickBestSrcsetUrl(srcset: String): String? {
        var bestUrl: String? = null
        var bestWidth = -1
        for (m in Regex("""(https?://\S+?)\s+(\d+)w(?:\s*,|\s*$)""").findAll(srcset)) {
            val url = m.groupValues[1]
            val width = m.groupValues[2].toIntOrNull() ?: 0
            if (bestUrl == null || width > bestWidth) {
                bestUrl = url
                bestWidth = width
            }
        }
        return bestUrl
    }

    private fun parseLdJson(raw: String, shortcode: String): InstagramParsedMedia? {
        return try {
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parseLdJsonObject(obj, shortcode)?.let { return it }
                }
                null
            } else {
                parseLdJsonObject(JSONObject(trimmed), shortcode)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseLdJsonObject(obj: JSONObject, shortcode: String): InstagramParsedMedia? {
        val ldType = obj.optString("@type").lowercase()
        val items = mutableListOf<ResolvedMediaItem>()
        val videos = obj.optJSONArray("video")
        if (videos != null) {
            for (i in 0 until videos.length()) {
                val v = videos.optJSONObject(i) ?: continue
                val url = v.optString("contentUrl").takeIf { it.startsWith("http") } ?: continue
                items.add(
                    buildItem(
                        index = items.size + 1,
                        id = "${shortcode}_${items.size + 1}",
                        type = MediaItemType.VIDEO,
                        url = url,
                        shortcode = shortcode,
                        mimeType = "video/mp4",
                        width = v.optInt("width").takeIf { it > 0 },
                        height = v.optInt("height").takeIf { it > 0 },
                    ),
                )
            }
        }
        if (items.isEmpty() && !ldType.contains("video")) {
            val images = obj.optJSONArray("image")
            if (images != null) {
                for (i in 0 until images.length()) {
                    val imgObj = images.optJSONObject(i)
                    val url = imgObj?.optString("contentUrl")?.takeIf { it.startsWith("http") }
                        ?: imgObj?.optString("url")?.takeIf { it.startsWith("http") }
                        ?: images.optString(i).takeIf { it.startsWith("http") }
                        ?: continue
                    items.add(
                        buildItem(
                            index = items.size + 1,
                            id = "${shortcode}_${items.size + 1}",
                            type = MediaItemType.IMAGE,
                            url = url,
                            shortcode = shortcode,
                            mimeType = guessImageMime(url),
                        ),
                    )
                }
            } else {
                val imageObj = obj.optJSONObject("image")
                val singleImg = imageObj?.optString("contentUrl")?.takeIf { it.startsWith("http") }
                    ?: imageObj?.optString("url")?.takeIf { it.startsWith("http") }
                    ?: obj.optString("image").takeIf { it.startsWith("http") }
                if (singleImg != null) {
                    items.add(
                        buildItem(
                            index = 1,
                            id = "${shortcode}_1",
                            type = MediaItemType.IMAGE,
                            url = singleImg,
                            shortcode = shortcode,
                            mimeType = guessImageMime(singleImg),
                        ),
                    )
                }
            }
        }
        if (items.isEmpty()) return null
        val authorObj = obj.optJSONObject("author")
        val author = authorObj?.optString("alternateName")?.removePrefix("@")?.takeIf { it.isNotBlank() }
            ?: authorObj?.optString("name")?.takeIf { it.isNotBlank() }
        val title = obj.optString("headline").takeIf { it.isNotBlank() }
            ?: obj.optString("articleBody").takeIf { it.isNotBlank() }
        return InstagramParsedMedia(
            shortcode = shortcode,
            title = title?.take(120),
            author = author,
            items = items,
        )
    }

    private fun parseOpenGraphFallback(
        doc: Document,
        shortcode: String,
        allowOgImageFallback: Boolean = true,
        rawHtml: String = "",
    ): InstagramParsedMedia? {
        val ogVideo = doc.selectFirst(
            "meta[property=og:video:secure_url], meta[property=og:video], meta[name=og:video:secure_url], meta[name=og:video]",
        )?.attr("content")?.trim()?.takeIf { it.startsWith("http") }
        val ogImage = extractOpenGraphImageUrl(doc)
        val ogTitle = doc.selectFirst("meta[property=og:title], meta[name=og:title]")
            ?.attr("content")?.takeIf { it.isNotBlank() }

        val items = mutableListOf<ResolvedMediaItem>()
        if (ogVideo != null) {
            items.add(
                buildItem(
                    index = 1,
                    id = "${shortcode}_1",
                    type = MediaItemType.VIDEO,
                    url = ogVideo,
                    shortcode = shortcode,
                    mimeType = "video/mp4",
                ),
            )
        } else if (allowOgImageFallback && ogImage != null && !hasVideoIndicators(doc, rawHtml)) {
            items.add(
                buildItem(
                    index = 1,
                    id = "${shortcode}_1",
                    type = MediaItemType.IMAGE,
                    url = ogImage,
                    shortcode = shortcode,
                    mimeType = guessImageMime(ogImage),
                ),
            )
        }
        if (items.isEmpty()) return null
        return InstagramParsedMedia(
            shortcode = shortcode,
            title = ogTitle?.take(120),
            items = items,
        )
    }

    private fun extractOpenGraphImageUrl(doc: Document): String? {
        val selectors = listOf(
            "meta[property=og:image:secure_url]",
            "meta[property=og:image]",
            "meta[name=og:image]",
            "meta[name=twitter:image:src]",
            "meta[name=twitter:image]",
            "meta[property=twitter:image]",
        )
        for (sel in selectors) {
            val url = doc.selectFirst(sel)?.attr("content")?.trim()
                ?.takeIf { it.startsWith("http") }
                ?: continue
            if (!isInstagramPlaceholderOrAvatarUrl(url)) {
                return url
            }
        }
        return null
    }

    private fun isInstagramPlaceholderOrAvatarUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("instagram_logo") ||
            lower.contains("rsrc.php") ||
            lower.contains("static.cdninstagram.com") ||
            lower.contains("static.xx.fbcdn.net") ||
            lower.contains("s150x150") ||
            lower.contains("s100x100") ||
            lower.contains("p50x50") ||
            lower.contains("profile_pic") ||
            lower.contains("t51.2885-19")
    }

    internal fun hasVideoIndicators(doc: Document, rawHtml: String): Boolean {
        if (doc.selectFirst("video, .EmbeddedMediaVideo, .VideoSprite, .videoSpritePlayButton") != null) {
            return true
        }
        if (doc.selectFirst(
                "meta[property^=og:video], meta[name^=og:video], meta[name=twitter:player], meta[property=twitter:player]",
            ) != null
        ) {
            return true
        }
        val ogType = doc.selectFirst("meta[property=og:type], meta[name=og:type]")
            ?.attr("content")?.lowercase().orEmpty()
        if (ogType.contains("video")) return true

        if (rawHtml.isNotEmpty()) {
            if (VIDEO_INDICATOR_REGEXES.any { it.containsMatchIn(rawHtml) }) {
                return true
            }
        }
        return false
    }

    private val VIDEO_INDICATOR_REGEXES = listOf(
        Regex(""""is_video"\s*:\s*true\b"""),
        Regex(""""video_url"\s*:\s*"https?://"""),
        Regex(""""video_versions"\s*:\s*\[\s*\{"""),
        Regex(""""media_type"\s*:\s*2\b"""),
    )

    /**
     * Recursively searches an arbitrary Instagram JSON tree for known media containers:
     * `xdt_api__v1__media__shortcode__web_info`, `xig_polaris_media`, `shortcode_media`,
     * `xdt_shortcode_media`, `items[]`, or direct media dictionaries (`video_versions` / `carousel_media`).
     */
    internal fun findBestMediaInJson(node: Any?, shortcode: String, depth: Int = 0): InstagramParsedMedia? {
        if (node == null || depth > 28) return null
        when (node) {
            is JSONObject -> {
                // Direct GraphQL keys
                node.optJSONObject("shortcode_media")?.let {
                    parseGraphqlMediaNode(it, shortcode)?.let { parsed -> return parsed }
                }
                node.optJSONObject("xdt_shortcode_media")?.let {
                    val hasCarousel = (it.optJSONArray("carousel_media")?.length() ?: 0) > 0
                    if (hasCarousel) {
                        parseXdtMediaDict(it, shortcode) ?: parseGraphqlMediaNode(it, shortcode)
                    } else {
                        parseGraphqlMediaNode(it, shortcode) ?: parseXdtMediaDict(it, shortcode)
                    }
                }?.let { return it }

                // Modern XDT web_info / polaris / clips wrappers
                val priorityKeys = listOf(
                    "xdt_api__v1__media__shortcode__web_info",
                    "xig_polaris_media",
                    "xdt_api__v1__clips__clips_on_logged_out_connection_v2",
                    "fetch__XDTMediaDict",
                )
                for (key in priorityKeys) {
                    if (node.has(key)) {
                        findBestMediaInJson(node.opt(key), shortcode, depth + 1)?.let { return it }
                    }
                }

                // Direct items array (V1 API or XDT web_info)
                node.optJSONArray("items")?.let { itemsArr ->
                    for (i in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.optJSONObject(i) ?: continue
                        val itemCode = itemObj.optString("code")
                        if (itemCode.isNotBlank() && itemCode != shortcode && itemsArr.length() > 1) {
                            continue
                        }
                        parseXdtMediaDict(itemObj, shortcode)?.let { return it }
                        parseGraphqlMediaNode(itemObj, shortcode)?.let { return it }
                        findBestMediaInJson(itemObj, shortcode, depth + 1)?.let { return it }
                    }
                    // If none matched shortcode exactly, take first valid item
                    for (i in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.optJSONObject(i) ?: continue
                        parseXdtMediaDict(itemObj, shortcode)?.let { return it }
                        parseGraphqlMediaNode(itemObj, shortcode)?.let { return it }
                        findBestMediaInJson(itemObj, shortcode, depth + 1)?.let { return it }
                    }
                }

                // Direct media dictionary
                if (node.has("carousel_media") || node.has("video_versions") || node.has("image_versions2")) {
                    parseXdtMediaDict(node, shortcode)?.let { return it }
                }
                if (node.has("edge_sidecar_to_children") || node.has("video_url") || node.has("display_url")) {
                    parseGraphqlMediaNode(node, shortcode)?.let { return it }
                }

                // Recurse child keys
                val keys = node.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key in priorityKeys || key == "items" || key == "shortcode_media" || key == "xdt_shortcode_media") continue
                    val child = node.opt(key)
                    if (child is JSONObject || child is JSONArray) {
                        findBestMediaInJson(child, shortcode, depth + 1)?.let { return it }
                    }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    val child = node.opt(i)
                    if (child is JSONObject || child is JSONArray) {
                        findBestMediaInJson(child, shortcode, depth + 1)?.let { return it }
                    }
                }
            }
        }
        return null
    }

    private fun JSONObject.optNonNullString(key: String): String? {
        if (isNull(key)) return null
        return optString(key, "").trim().takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    }

    internal fun parseGraphqlMediaNode(media: JSONObject, fallbackShortcode: String): InstagramParsedMedia? {
        val code = media.optNonNullString("shortcode") ?: fallbackShortcode
        val mediaId = media.optNonNullString("id")
        val owner = media.optJSONObject("owner") ?: media.optJSONObject("user")
        val author = owner?.optNonNullString("username")
        val isPrivate = owner?.optBoolean("is_private", false) == true

        val caption = media.optJSONObject("edge_media_to_caption")
            ?.optJSONArray("edges")
            ?.optJSONObject(0)
            ?.optJSONObject("node")
            ?.optNonNullString("text")
            ?: media.optJSONObject("caption")?.optNonNullString("text")

        val items = mutableListOf<ResolvedMediaItem>()
        val sidecarEdges = media.optJSONObject("edge_sidecar_to_children")?.optJSONArray("edges")
        if (sidecarEdges != null && sidecarEdges.length() > 0) {
            for (i in 0 until sidecarEdges.length()) {
                val child = sidecarEdges.optJSONObject(i)?.optJSONObject("node") ?: continue
                extractSingleGraphqlItem(child, code, items.size + 1)?.let { items.add(it) }
            }
        } else {
            extractSingleGraphqlItem(media, code, 1)?.let { items.add(it) }
        }

        if (items.isEmpty()) return null
        return InstagramParsedMedia(
            shortcode = code,
            mediaId = mediaId,
            title = caption?.take(120),
            author = author,
            items = items,
            isPrivate = isPrivate,
        )
    }

    private fun extractSingleGraphqlItem(node: JSONObject, shortcode: String, index: Int): ResolvedMediaItem? {
        val isVideo = node.optBoolean("is_video", false) ||
            (!node.isNull("video_url") && node.optString("video_url").startsWith("http"))
        val dims = node.optJSONObject("dimensions")
        val width = dims?.optInt("width")?.takeIf { it > 0 }
        val height = dims?.optInt("height")?.takeIf { it > 0 }
        val duration = node.optDouble("video_duration").takeIf { !it.isNaN() && it > 0.0 }

        if (isVideo) {
            val videoUrl = node.optString("video_url").takeIf { it.startsWith("http") }
                ?: pickBestCandidateUrl(node.optJSONArray("video_versions"))?.first
            if (videoUrl != null) {
                return buildItem(
                    index = index,
                    id = "${shortcode}_$index",
                    type = MediaItemType.VIDEO,
                    url = videoUrl,
                    shortcode = shortcode,
                    mimeType = "video/mp4",
                    width = width,
                    height = height,
                    durationSeconds = duration,
                )
            }
        }

        val bestRes = pickBestDisplayResource(node.optJSONArray("display_resources"))
        val imgUrl = bestRes?.first
            ?: node.optString("display_url").takeIf { it.startsWith("http") }
            ?: pickBestCandidateUrl(node.optJSONObject("image_versions2")?.optJSONArray("candidates"))?.first
            ?: return null

        return buildItem(
            index = index,
            id = "${shortcode}_$index",
            type = MediaItemType.IMAGE,
            url = imgUrl,
            shortcode = shortcode,
            mimeType = guessImageMime(imgUrl),
            width = bestRes?.second ?: width,
            height = bestRes?.third ?: height,
        )
    }

    internal fun parseXdtMediaDict(media: JSONObject, fallbackShortcode: String): InstagramParsedMedia? {
        val code = media.optNonNullString("code")
            ?: media.optNonNullString("shortcode")
            ?: fallbackShortcode
        val mediaId = media.optNonNullString("pk")
            ?: media.optNonNullString("id")
        val user = media.optJSONObject("user") ?: media.optJSONObject("owner")
        val author = user?.optNonNullString("username")
        val isPrivate = user?.optBoolean("is_private", false) == true
        val caption = media.optJSONObject("caption")?.optNonNullString("text")

        val items = mutableListOf<ResolvedMediaItem>()
        val carousel = media.optJSONArray("carousel_media")
        if (carousel != null && carousel.length() > 0) {
            for (i in 0 until carousel.length()) {
                val child = carousel.optJSONObject(i) ?: continue
                extractSingleXdtItem(child, code, items.size + 1)?.let { items.add(it) }
            }
        } else {
            extractSingleXdtItem(media, code, 1)?.let { items.add(it) }
        }

        if (items.isEmpty()) return null
        return InstagramParsedMedia(
            shortcode = code,
            mediaId = mediaId,
            title = caption?.take(120),
            author = author,
            items = items,
            isPrivate = isPrivate,
        )
    }

    private fun extractSingleXdtItem(node: JSONObject, shortcode: String, index: Int): ResolvedMediaItem? {
        val mediaType = node.optInt("media_type", -1)
        val duration = node.optDouble("video_duration").takeIf { !it.isNaN() && it > 0.0 }
        val origW = node.optInt("original_width").takeIf { it > 0 }
        val origH = node.optInt("original_height").takeIf { it > 0 }

        val bestVideo = pickBestCandidateUrl(node.optJSONArray("video_versions"))
        if (bestVideo != null && mediaType != 1) {
            return buildItem(
                index = index,
                id = "${shortcode}_$index",
                type = MediaItemType.VIDEO,
                url = bestVideo.first,
                shortcode = shortcode,
                mimeType = "video/mp4",
                width = bestVideo.second ?: origW,
                height = bestVideo.third ?: origH,
                durationSeconds = duration,
            )
        }

        val bestImg = pickBestCandidateUrl(node.optJSONObject("image_versions2")?.optJSONArray("candidates"))
            ?: node.optString("display_url").takeIf { it.startsWith("http") }?.let { Triple(it, origW, origH) }
            ?: return null

        return buildItem(
            index = index,
            id = "${shortcode}_$index",
            type = MediaItemType.IMAGE,
            url = bestImg.first,
            shortcode = shortcode,
            mimeType = guessImageMime(bestImg.first),
            width = bestImg.second ?: origW,
            height = bestImg.third ?: origH,
        )
    }

    private const val SHORTCODE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    /**
     * Converts a post/reel shortcode to its numeric media id (public base-64 encoding used by
     * Instagram URLs). Long shortcodes (private-account links) carry the id in the first 11 chars.
     */
    internal fun shortcodeToMediaId(shortcode: String): String? {
        val code = shortcode.trim().take(11)
        if (code.isEmpty()) return null
        var acc = java.math.BigInteger.ZERO
        val base = java.math.BigInteger.valueOf(64)
        for (ch in code) {
            val v = SHORTCODE_ALPHABET.indexOf(ch)
            if (v < 0) return null
            acc = acc.multiply(base).add(java.math.BigInteger.valueOf(v.toLong()))
        }
        return acc.toString()
    }

    /** `GET /api/v1/users/web_profile_info/?username=` → numeric user id. */
    internal fun parseWebProfileUserId(jsonText: String): String? {
        return try {
            JSONObject(jsonText).optJSONObject("data")?.optJSONObject("user")
                ?.optNonNullString("id")
                ?.takeIf { id -> id.all { it.isDigit() } }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * `GET /api/v1/feed/reels_media/?reel_ids=<userId|highlight:id>` → ordered story items.
     * When [storyId] is given, only that story is returned (matched by `pk` or `id` prefix).
     */
    internal fun parseStoryReelsJson(jsonText: String, storyId: String?, fallbackName: String): InstagramParsedMedia? {
        val root = try { JSONObject(jsonText) } catch (_: Exception) { return null }
        val reels = mutableListOf<JSONObject>()
        root.optJSONArray("reels_media")?.let { arr ->
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { reels += it }
        }
        if (reels.isEmpty()) {
            root.optJSONObject("reels")?.let { obj ->
                val keys = obj.keys()
                while (keys.hasNext()) obj.optJSONObject(keys.next())?.let { reels += it }
            }
        }
        var author: String? = null
        val nodes = mutableListOf<JSONObject>()
        for (reel in reels) {
            if (author == null) author = reel.optJSONObject("user")?.optNonNullString("username")
            val arr = reel.optJSONArray("items") ?: continue
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { nodes += it }
        }
        val selected = if (storyId.isNullOrBlank()) {
            nodes
        } else {
            nodes.filter { n ->
                n.optNonNullString("pk") == storyId || n.optNonNullString("id")?.substringBefore('_') == storyId
            }
        }
        if (selected.isEmpty()) return null
        val name = "story_" + (author ?: fallbackName).replace(Regex("""[^A-Za-z0-9_.-]"""), "_")
        val items = mutableListOf<ResolvedMediaItem>()
        for (node in selected) {
            extractSingleXdtItem(node, name, items.size + 1)?.let { items += it }
        }
        if (items.isEmpty()) return null
        return InstagramParsedMedia(
            shortcode = storyId ?: name,
            mediaId = storyId,
            title = author?.let { "Story de @$it" },
            author = author,
            items = items,
        )
    }

    /**
     * Sorts `video_versions` or `image_versions2.candidates` by pixel area (`width * height`) descending
     * and returns `(url, width, height)` for the highest-resolution candidate.
     */
    private fun pickBestCandidateUrl(arr: JSONArray?): Triple<String, Int?, Int?>? {
        if (arr == null || arr.length() == 0) return null
        var bestUrl: String? = null
        var bestW: Int? = null
        var bestH: Int? = null
        var bestArea = -1L

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("url").takeIf { it.startsWith("http") } ?: continue
            val w = obj.optInt("width").takeIf { it > 0 }
            val h = obj.optInt("height").takeIf { it > 0 }
            val area = if (w != null && h != null) w.toLong() * h.toLong() else 0L
            if (bestUrl == null || area > bestArea) {
                bestUrl = url
                bestW = w
                bestH = h
                bestArea = area
            }
        }
        return bestUrl?.let { Triple(it, bestW, bestH) }
    }

    private fun pickBestDisplayResource(arr: JSONArray?): Triple<String, Int?, Int?>? {
        if (arr == null || arr.length() == 0) return null
        var bestUrl: String? = null
        var bestW: Int? = null
        var bestH: Int? = null
        var bestArea = -1L
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("src").takeIf { it.startsWith("http") } ?: continue
            val w = obj.optInt("config_width").takeIf { it > 0 }
            val h = obj.optInt("config_height").takeIf { it > 0 }
            val area = if (w != null && h != null) w.toLong() * h.toLong() else 0L
            if (bestUrl == null || area > bestArea) {
                bestUrl = url
                bestW = w
                bestH = h
                bestArea = area
            }
        }
        return bestUrl?.let { Triple(it, bestW, bestH) }
    }

    private fun buildItem(
        index: Int,
        id: String,
        type: MediaItemType,
        url: String,
        shortcode: String,
        mimeType: String,
        width: Int? = null,
        height: Int? = null,
        durationSeconds: Double? = null,
    ): ResolvedMediaItem {
        val ext = when {
            type == MediaItemType.VIDEO -> "mp4"
            mimeType == "image/png" -> "png"
            mimeType == "image/webp" -> "webp"
            else -> "jpg"
        }
        val cleanCode = shortcode.replace(Regex("""[^A-Za-z0-9_-]"""), "_").take(32).ifBlank { "ig" }
        val fileName = "instagram_${cleanCode}_${index.toString().padStart(2, '0')}.$ext"
        return ResolvedMediaItem(
            index = index,
            id = id,
            type = type,
            url = url,
            fileName = fileName,
            mimeType = mimeType,
            width = width,
            height = height,
            durationSeconds = durationSeconds,
            headers = mapOf("Referer" to "https://www.instagram.com/"),
        )
    }

    internal fun guessImageMime(url: String): String {
        val path = try { URI(url).path.orEmpty().lowercase() } catch (_: Exception) { url.lowercase() }
        return when {
            path.endsWith(".png") -> "image/png"
            path.endsWith(".webp") -> "image/webp"
            else -> "image/jpeg"
        }
    }

    private fun extractBalancedJsonAfterKey(source: String, key: String): JSONObject? {
        val idx = source.indexOf(key)
        if (idx < 0) return null
        val braceIdx = source.indexOf('{', idx + key.length)
        if (braceIdx < 0) return null
        val jsonSlice = sliceBalancedBraces(source, braceIdx) ?: return null
        return try {
            JSONObject(jsonSlice)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractEscapedContextJson(source: String): JSONObject? {
        val keyMatch = Regex("""["']contextJSON["']\s*:\s*(["'])""").find(source) ?: return null
        val quoteChar = keyMatch.groupValues[1][0]
        val startIdx = keyMatch.range.last + 1
        val rawLiteral = sliceQuotedBody(source, startIdx, quoteChar) ?: return null
        val unescaped = if (quoteChar == '"') {
            try {
                org.json.JSONTokener("\"$rawLiteral\"").nextValue() as? String
            } catch (_: Exception) {
                null
            }
        } else {
            null
        } ?: rawLiteral
            .replace("\\\\", "\\")
            .replace("\\\"", "\"")
            .replace("\\'", "'")
            .replace("\\/", "/")
        return try {
            JSONObject(unescaped)
        } catch (_: Exception) {
            null
        }
    }

    private fun sliceQuotedBody(text: String, startIdx: Int, quoteChar: Char): String? {
        var escaped = false
        for (i in startIdx until text.length) {
            val c = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\') {
                escaped = true
                continue
            }
            if (c == quoteChar) {
                return text.substring(startIdx, i)
            }
        }
        return null
    }

    private fun extractAssignedJson(source: String, varName: String): JSONObject? {
        val idx = source.indexOf(varName)
        if (idx < 0) return null
        val eqIdx = source.indexOf('=', idx + varName.length)
        if (eqIdx < 0) return null
        val braceIdx = source.indexOf('{', eqIdx)
        if (braceIdx < 0) return null
        val slice = sliceBalancedBraces(source, braceIdx) ?: return null
        return try {
            JSONObject(slice)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractAdditionalDataJson(source: String): JSONObject? {
        val idx = source.indexOf("__additionalDataLoaded")
        if (idx < 0) return null
        val commaIdx = source.indexOf(',', idx)
        if (commaIdx < 0) return null
        val braceIdx = source.indexOf('{', commaIdx)
        if (braceIdx < 0) return null
        val slice = sliceBalancedBraces(source, braceIdx) ?: return null
        return try {
            JSONObject(slice)
        } catch (_: Exception) {
            null
        }
    }

    private fun sliceBalancedBraces(text: String, openIdx: Int): String? {
        if (openIdx < 0 || openIdx >= text.length || text[openIdx] != '{') return null
        var depth = 0
        var inString = false
        var escaped = false
        for (i in openIdx until text.length) {
            val c = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\' && inString) {
                escaped = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (c == '{') depth++
                else if (c == '}') {
                    depth--
                    if (depth == 0) {
                        return text.substring(openIdx, i + 1)
                    }
                }
            }
        }
        return null
    }
}
