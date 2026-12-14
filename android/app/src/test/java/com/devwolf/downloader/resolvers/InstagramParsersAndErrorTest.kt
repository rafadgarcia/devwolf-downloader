package com.devwolf.downloader.resolvers

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class InstagramParsersAndErrorTest {

    @Test
    fun responseStructureReportsOnlyApprovedFieldNames() {
        val body = """{"items":[{"image_versions2":{"candidates":[{"url":"https://private.example/secret?token=abc"}]}}, {"message":"private caption"}],"sessionid":"secret-cookie","private_field":"secret-value"}"""
        val summary = InstagramParsers.describeResponseStructure(body)
        assertEquals("format=json_object; fields=items,image_versions2,candidates,message", summary)
        assertFalse(summary.contains("secret"))
        assertFalse(summary.contains("private"))
        assertFalse(summary.contains("https"))
    }

    @Test
    fun parsesInstagramReelFromXdtWebInfoSelectingHighestResolutionVideo() {
        val html = """
            <html><head><title>Instagram</title></head><body>
            <script type="application/json">
            {
              "require": [["ScheduledServerJS", "handle", null, [{
                "__bbox": {
                  "result": {
                    "data": {
                      "xdt_api__v1__media__shortcode__web_info": {
                        "items": [{
                          "pk": "345678901234567890",
                          "code": "C9ReelTest1",
                          "media_type": 2,
                          "original_width": 1080,
                          "original_height": 1920,
                          "video_duration": 18.4,
                          "user": { "username": "devwolf_creator", "is_private": false },
                          "caption": { "text": "Teste de Reel 1080p" },
                          "video_versions": [
                            { "width": 480, "height": 854, "url": "https://scontent.cdninstagram.com/v/low_480.mp4" },
                            { "width": 1080, "height": 1920, "url": "https://scontent.cdninstagram.com/v/hd_1080.mp4" },
                            { "width": 720, "height": 1280, "url": "https://scontent.cdninstagram.com/v/sd_720.mp4" }
                          ]
                        }]
                      }
                    }
                  }
                }
              }]]]
            }
            </script>
            </body></html>
        """.trimIndent()

        val parsed = InstagramParsers.parseWebPageHtml(html, "C9ReelTest1", allowOgImageFallback = false)
        assertNotNull(parsed)
        assertEquals("C9ReelTest1", parsed?.shortcode)
        assertEquals("devwolf_creator", parsed?.author)
        assertEquals("Teste de Reel 1080p", parsed?.title)
        assertFalse(parsed?.isPrivate ?: true)
        assertEquals(1, parsed?.items?.size)

        val item = parsed!!.items.first()
        assertEquals(MediaItemType.VIDEO, item.type)
        assertEquals("https://scontent.cdninstagram.com/v/hd_1080.mp4", item.url)
        assertEquals(1080, item.width)
        assertEquals(1920, item.height)
        assertEquals(18.4, item.durationSeconds ?: 0.0, 0.01)
    }

    @Test
    fun parsesInstagramSinglePhotoFromPolarisMediaJson() {
        val html = """
            <html><body>
            <script type="application/json">
            {
              "xig_polaris_media": {
                "code": "C9PhotoOne1",
                "media_type": 1,
                "user": { "username": "foto_autor", "is_private": false },
                "caption": { "text": "Foto única em alta" },
                "image_versions2": {
                  "candidates": [
                    { "width": 640, "height": 800, "url": "https://scontent.cdninstagram.com/v/photo_640.jpg" },
                    { "width": 1080, "height": 1350, "url": "https://scontent.cdninstagram.com/v/photo_1080.jpg" }
                  ]
                }
              }
            }
            </script>
            </body></html>
        """.trimIndent()

        val parsed = InstagramParsers.parseWebPageHtml(html, "C9PhotoOne1")
        assertNotNull(parsed)
        assertEquals(1, parsed?.items?.size)
        val item = parsed!!.items.first()
        assertEquals(MediaItemType.IMAGE, item.type)
        assertEquals("https://scontent.cdninstagram.com/v/photo_1080.jpg", item.url)
        assertEquals("image/jpeg", item.mimeType)
        assertEquals(1080, item.width)
        assertEquals(1350, item.height)
    }

    @Test
    fun parsesMixedPhotoAndVideoCarouselFromEmbedCaptionedAndWebJsonPreservingOrder() {
        val embedHtml = """
            <html><body>
            <script>
            window.__initEmbed({
              "contextJSON": {
                "gql_data": {
                  "shortcode_media": {
                    "shortcode": "C9MixCar1",
                    "owner": { "username": "carrossel_oficial", "is_private": false },
                    "edge_media_to_caption": { "edges": [{ "node": { "text": "Carrossel misto 3 itens" } }] },
                    "edge_sidecar_to_children": {
                      "edges": [
                        {
                          "node": {
                            "is_video": false,
                            "dimensions": { "width": 1080, "height": 1350 },
                            "display_url": "https://scontent.cdninstagram.com/v/slide1.jpg"
                          }
                        },
                        {
                          "node": {
                            "is_video": true,
                            "dimensions": { "width": 1080, "height": 1350 },
                            "video_duration": 11.2,
                            "video_url": "https://scontent.cdninstagram.com/v/slide2.mp4",
                            "display_url": "https://scontent.cdninstagram.com/v/slide2_thumb.jpg"
                          }
                        },
                        {
                          "node": {
                            "is_video": false,
                            "display_resources": [
                              { "src": "https://scontent.cdninstagram.com/v/slide3_640.jpg", "config_width": 640, "config_height": 640 },
                              { "src": "https://scontent.cdninstagram.com/v/slide3_1080.jpg", "config_width": 1080, "config_height": 1080 }
                            ]
                          }
                        }
                      ]
                    }
                  }
                }
              }
            });
            </script>
            </body></html>
        """.trimIndent()

        val parsed = InstagramParsers.parseEmbedCaptionedHtml(embedHtml, "C9MixCar1")
        assertNotNull(parsed)
        assertEquals("carrossel_oficial", parsed?.author)
        assertEquals(3, parsed?.items?.size)

        val items = parsed!!.items
        assertEquals(1, items[0].index)
        assertEquals(MediaItemType.IMAGE, items[0].type)
        assertEquals("https://scontent.cdninstagram.com/v/slide1.jpg", items[0].url)
        assertTrue(items[0].fileName.endsWith("_01.jpg"))

        assertEquals(2, items[1].index)
        assertEquals(MediaItemType.VIDEO, items[1].type)
        assertEquals("https://scontent.cdninstagram.com/v/slide2.mp4", items[1].url)
        assertTrue(items[1].fileName.endsWith("_02.mp4"))
        assertEquals(11.2, items[1].durationSeconds ?: 0.0, 0.01)

        assertEquals(3, items[2].index)
        assertEquals(MediaItemType.IMAGE, items[2].type)
        assertEquals("https://scontent.cdninstagram.com/v/slide3_1080.jpg", items[2].url)
        assertTrue(items[2].fileName.endsWith("_03.jpg"))
    }

    @Test
    fun parsesLdJsonAndLegacySharedDataAndAdditionalData() {
        val ldHtml = """
            <html><head>
            <script type="application/ld+json">
            {
              "@type": "VideoObject",
              "headline": "Post via LD-JSON",
              "author": { "alternateName": "@autor_ld" },
              "video": [{ "contentUrl": "https://scontent.cdninstagram.com/v/ld_video.mp4", "width": 720, "height": 1280 }]
            }
            </script>
            </head></html>
        """.trimIndent()
        val ldParsed = InstagramParsers.parseWebPageHtml(ldHtml, "LdCode1")
        assertNotNull(ldParsed)
        assertEquals("autor_ld", ldParsed?.author)
        assertEquals(MediaItemType.VIDEO, ldParsed?.items?.first()?.type)

        val legacyHtml = """
            <html><body><script>
            window._sharedData = {"entry_data":{"PostPage":[{"graphql":{"shortcode_media":{"shortcode":"Leg123","is_video":true,"video_url":"https://scontent.cdninstagram.com/v/legacy.mp4","display_url":"https://scontent.cdninstagram.com/v/legacy.jpg"}}}]}};
            </script></body></html>
        """.trimIndent()
        val legacyParsed = InstagramParsers.parseWebPageHtml(legacyHtml, "Leg123")
        assertNotNull(legacyParsed)
        assertEquals("https://scontent.cdninstagram.com/v/legacy.mp4", legacyParsed?.items?.first()?.url)
    }

    @Test
    fun accuratelyClassifiesStructuredErrorsWithoutMisclassifyingParserMissAsPrivateMedia() {
        // 1. Generic HTML structure change / parser miss -> EXTRACTION_FAILED (NEVER PRIVATE_MEDIA!)
        assertEquals(
            DevwolfErrorCode.EXTRACTION_FAILED,
            InstagramParsers.classifyFailure(
                statusCode = 200,
                finalUrl = "https://www.instagram.com/reel/AbCd123/",
                body = "<html><body><div>New layout without expected JSON keys</div></body></html>",
                hasSessionCookie = false,
            ),
        )

        // 2. Real private account -> PRIVATE_MEDIA (terminal)
        assertEquals(
            DevwolfErrorCode.PRIVATE_MEDIA,
            InstagramParsers.classifyFailure(
                statusCode = 200,
                finalUrl = "https://www.instagram.com/p/Priv123/",
                body = """{"user":{"is_private":true},"message":"This account is private"}""",
                hasSessionCookie = false,
            ),
        )

        // 3. Login wall -> AUTH_REQUIRED (terminal)
        assertEquals(
            DevwolfErrorCode.AUTH_REQUIRED,
            InstagramParsers.classifyFailure(
                statusCode = 200,
                finalUrl = "https://www.instagram.com/accounts/login/?next=/p/Auth123/",
                body = """<html><body>Log in to see photos and videos</body></html>""",
                hasSessionCookie = false,
            ),
        )

        // 4. Rate limit -> RATE_LIMITED (terminal)
        assertEquals(
            DevwolfErrorCode.RATE_LIMITED,
            InstagramParsers.classifyFailure(
                statusCode = 429,
                finalUrl = "https://www.instagram.com/p/Rate123/",
                body = """{"message":"Please wait a few minutes before you try again."}""",
                hasSessionCookie = false,
            ),
        )

        // 5. Challenge / Captcha -> CAPTCHA_REQUIRED (terminal)
        assertEquals(
            DevwolfErrorCode.CAPTCHA_REQUIRED,
            InstagramParsers.classifyFailure(
                statusCode = 400,
                finalUrl = "https://www.instagram.com/challenge/",
                body = """{"message":"checkpoint_required"}""",
                hasSessionCookie = true,
            ),
        )

        // 6. Removed / 404 post -> MEDIA_UNAVAILABLE (terminal)
        assertEquals(
            DevwolfErrorCode.MEDIA_UNAVAILABLE,
            InstagramParsers.classifyFailure(
                statusCode = 404,
                finalUrl = "https://www.instagram.com/p/Gone123/",
                body = """<html><body>Sorry, this page isn't available.</body></html>""",
                hasSessionCookie = false,
            ),
        )

        // 7. hCaptcha iframe / visible challenge -> CAPTCHA_REQUIRED, while <script>-only strings -> EXTRACTION_FAILED
        assertEquals(
            DevwolfErrorCode.CAPTCHA_REQUIRED,
            InstagramParsers.classifyFailure(
                statusCode = 200,
                finalUrl = "https://www.instagram.com/p/Cap123/",
                body = """<html><body><iframe src="https://newassets.hcaptcha.com/captcha/v1/..."></iframe></body></html>""",
                hasSessionCookie = true,
            ),
        )
        assertEquals(
            DevwolfErrorCode.EXTRACTION_FAILED,
            InstagramParsers.classifyFailure(
                statusCode = 200,
                finalUrl = "https://www.instagram.com/p/Shell123/",
                body = """<html><body><script>window.__cfg={"captcha":"arkose","is_private":true,"route":"/challenge/"};</script></body></html>""",
                hasSessionCookie = true,
            ),
        )
    }

    @Test
    fun ytdlpAgeWarningDoesNotTriggerFalsePrivateMediaOrFatalFailure() {
        val stderrWithAgeWarning = """
            WARNING: [generic] yt-dlp is more than 90 days old. Please update!
            ERROR: [TikTok] Unable to extract webpage video data; please report this issue
        """.trimIndent()
        val (code, _) = ErrorClassifier.fromYtdlpOutput(stderrWithAgeWarning)
        assertEquals(DevwolfErrorCode.EXTRACTOR_OUTDATED, code)
        assertFalse(code.isTerminal)

        // Up-to-date yt-dlp printing standard ExtractorError boilerplate MUST NOT trigger false EXTRACTOR_OUTDATED
        val currentYtdlpError = "ERROR: [TikTok] 7391: Unable to extract webpage video data; please report this issue on https://github.com/yt-dlp/yt-dlp/issues?q= . Make sure you are using the latest version"
        val (tikTokCode, tikTokMsg) = ErrorClassifier.fromYtdlpOutput(currentYtdlpError)
        assertEquals(DevwolfErrorCode.EXTRACTION_FAILED, tikTokCode)
        assertTrue(tikTokMsg.contains("Unable to extract webpage video data"))
        assertFalse(tikTokMsg.contains("latest version"))

        val fatalOnly = ErrorClassifier.extractFatalErrorLines("WARNING: yt-dlp is more than 90 days old\nERROR: HTTP Error 429: Too Many Requests")
        assertFalse(fatalOnly.contains("90 days"))
        assertTrue(fatalOnly.contains("429"))
        assertNull(InstagramParsers.parseWebPageHtml("<html><body>Empty</body></html>", "None1"))
    }

    @Test
    fun parsesApiPhotoPayloadsForV1ItemsGraphImageAndXdtCarousel() {
        // 1. V1 API items[0] with media_type == 1 & image_versions2
        val v1Photo = InstagramParsers.parseApiMediaJson(
            """
            {
              "items": [{
                "pk": "3882353989779725548",
                "code": "Dg2jcsluxzs",
                "media_type": 1,
                "user": { "username": "foto_user", "is_private": false },
                "caption": { "text": "Foto V1 API" },
                "image_versions2": {
                  "candidates": [
                    { "width": 640, "height": 800, "url": "https://scontent.cdninstagram.com/v/p640.jpg" },
                    { "width": 1080, "height": 1350, "url": "https://scontent.cdninstagram.com/v/p1080.jpg" }
                  ]
                }
              }],
              "status": "ok"
            }
            """.trimIndent(),
            "Dg2jcsluxzs",
        )
        assertNotNull(v1Photo)
        assertEquals(1, v1Photo!!.items.size)
        assertEquals(MediaItemType.IMAGE, v1Photo.items[0].type)
        assertEquals("https://scontent.cdninstagram.com/v/p1080.jpg", v1Photo.items[0].url)
        assertEquals("foto_user", v1Photo.author)

        // 2. GraphQL graphql.shortcode_media GraphImage
        val graphImage = InstagramParsers.parseApiMediaJson(
            """
            {
              "graphql": {
                "shortcode_media": {
                  "__typename": "GraphImage",
                  "shortcode": "Dg2jcsluxzs",
                  "is_video": false,
                  "owner": { "username": "gql_author", "is_private": false },
                  "display_url": "https://scontent.cdninstagram.com/v/gql_base.jpg",
                  "display_resources": [
                    { "src": "https://scontent.cdninstagram.com/v/gql_640.jpg", "config_width": 640, "config_height": 640 },
                    { "src": "https://scontent.cdninstagram.com/v/gql_1080.jpg", "config_width": 1080, "config_height": 1080 }
                  ]
                }
              }
            }
            """.trimIndent(),
            "Dg2jcsluxzs",
        )
        assertNotNull(graphImage)
        assertEquals(1, graphImage!!.items.size)
        assertEquals(MediaItemType.IMAGE, graphImage.items[0].type)
        assertEquals("https://scontent.cdninstagram.com/v/gql_1080.jpg", graphImage.items[0].url)
        assertEquals("gql_author", graphImage.author)

        // 3. data.xdt_shortcode_media with carousel_media preserves all slides instead of parent display_url
        val xdtCarousel = InstagramParsers.parseApiMediaJson(
            """
            {
              "data": {
                "xdt_shortcode_media": {
                  "shortcode": "Dg2jcsluxzs",
                  "display_url": "https://scontent.cdninstagram.com/v/cover_only.jpg",
                  "carousel_media": [
                    { "media_type": 1, "image_versions2": { "candidates": [{ "width": 1080, "height": 1350, "url": "https://scontent.cdninstagram.com/v/c1.jpg" }] } },
                    { "media_type": 1, "image_versions2": { "candidates": [{ "width": 1080, "height": 1350, "url": "https://scontent.cdninstagram.com/v/c2.jpg" }] } }
                  ]
                }
              }
            }
            """.trimIndent(),
            "Dg2jcsluxzs",
        )
        assertNotNull(xdtCarousel)
        assertEquals(2, xdtCarousel!!.items.size)
        assertEquals("https://scontent.cdninstagram.com/v/c1.jpg", xdtCarousel.items[0].url)
        assertEquals("https://scontent.cdninstagram.com/v/c2.jpg", xdtCarousel.items[1].url)
    }

    @Test
    fun webPageAndEmbedPhotoFallbacksResolveImagesWhileGuardingAgainstVideoThumbnails() {
        // 1. WebPage Relay JSON script containing only image_versions2 (no video_versions/carousel_media)
        val relayPhotoHtml = """
            <html><body>
            <script type="application/json">
            {"require":[["RelayPrefetchedStreamCache","next",[],[{"__bbox":{"result":{"data":{"media_post":{"code":"Dg2jcsluxzs","media_type":1,"image_versions2":{"candidates":[{"width":1080,"height":1350,"url":"https://scontent.cdninstagram.com/v/relay_photo.jpg"}]}}}}}}]]]}
            </script>
            </body></html>
        """.trimIndent()
        val relayParsed = InstagramParsers.parseWebPageHtml(relayPhotoHtml, "Dg2jcsluxzs", allowOgImageFallback = false)
        assertNotNull(relayParsed)
        assertEquals(MediaItemType.IMAGE, relayParsed!!.items.single().type)
        assertEquals("https://scontent.cdninstagram.com/v/relay_photo.jpg", relayParsed.items.single().url)

        // 2. LD+JSON ImageObject (image as nested object)
        val ldImageHtml = """
            <html><head>
            <script type="application/ld+json">
            {"@type":"ImageObject","image":{"@type":"ImageObject","url":"https://scontent.cdninstagram.com/v/ld_photo.jpg"}}
            </script>
            </head></html>
        """.trimIndent()
        val ldImageParsed = InstagramParsers.parseWebPageHtml(ldImageHtml, "Dg2jcsluxzs", allowOgImageFallback = false)
        assertEquals("https://scontent.cdninstagram.com/v/ld_photo.jpg", ldImageParsed?.items?.single()?.url)

        // 3. OpenGraph / Twitter image fallback works for /p/ photo posts without video indicators
        val ogPhotoHtml = """
            <html><head>
              <meta name="twitter:image" content="https://scontent.cdninstagram.com/v/tw_photo.jpg" />
            </head><body></body></html>
        """.trimIndent()
        val ogParsed = InstagramParsers.parseWebPageHtml(ogPhotoHtml, "Dg2jcsluxzs", allowOgImageFallback = true)
        assertNotNull(ogParsed)
        assertEquals(MediaItemType.IMAGE, ogParsed!!.items.single().type)
        assertEquals("https://scontent.cdninstagram.com/v/tw_photo.jpg", ogParsed.items.single().url)

        // 4. OpenGraph MUST NOT return a video cover thumbnail when video indicators exist or fallback is disabled
        val videoThumbWithIsVideo = """
            <html><head>
              <meta property="og:image" content="https://scontent.cdninstagram.com/v/video_cover.jpg" />
            </head><body>
              <script>{"is_video":true}</script>
            </body></html>
        """.trimIndent()
        assertNull(InstagramParsers.parseWebPageHtml(videoThumbWithIsVideo, "Vid123", allowOgImageFallback = true))
        assertNull(InstagramParsers.parseWebPageHtml(ogPhotoHtml, "Reel123", allowOgImageFallback = false))

        // 5. Embed DOM fallback resolves EmbeddedMediaImage / scontent img (ignoring Header avatar)
        val embedPhotoHtml = """
            <html><body>
              <div class="Embed">
                <div class="Header"><img class="Avatar" src="https://scontent.cdninstagram.com/s150x150/avatar.jpg" /></div>
                <div class="EmbedFrame">
                  <img class="EmbeddedMediaImage" src="https://scontent.cdninstagram.com/v/embed_640.jpg"
                       srcset="https://scontent.cdninstagram.com/v/embed_640.jpg 640w, https://scontent.cdninstagram.com/v/embed_1080.jpg 1080w" />
                </div>
              </div>
            </body></html>
        """.trimIndent()
        val embedParsed = InstagramParsers.parseEmbedCaptionedHtml(embedPhotoHtml, "Dg2jcsluxzs", allowImageFallback = true)
        assertNotNull(embedParsed)
        assertEquals(MediaItemType.IMAGE, embedParsed!!.items.single().type)
        assertEquals("https://scontent.cdninstagram.com/v/embed_1080.jpg", embedParsed.items.single().url)

        // 6. Embed with <video> or VideoSprite MUST NOT fall back to EmbeddedMediaImage cover
        val embedVideoHtml = """
            <html><body>
              <div class="Embed">
                <video class="EmbeddedMediaVideo" poster="https://scontent.cdninstagram.com/v/cover.jpg"></video>
                <img class="EmbeddedMediaImage" src="https://scontent.cdninstagram.com/v/cover.jpg" />
              </div>
            </body></html>
        """.trimIndent()
        assertNull(InstagramParsers.parseEmbedCaptionedHtml(embedVideoHtml, "VidEmbed1", allowImageFallback = true))

        // 7. Escaped contextJSON containing `}"` inside caption still parses cleanly
        val escapedEmbedHtml = """
            <html><body><script>
            window.__init({"contextJSON":"{\"context\":{\"gql_data\":{\"shortcode_media\":{\"shortcode\":\"Esc123\",\"is_video\":false,\"edge_media_to_caption\":{\"edges\":[{\"node\":{\"text\":\"Caption with }\\\" inside\"}}]},\"display_url\":\"https://scontent.cdninstagram.com/v/escaped.jpg\"}}}}"});
            </script></body></html>
        """.trimIndent()
        val escapedParsed = InstagramParsers.parseEmbedCaptionedHtml(escapedEmbedHtml, "Esc123")
        assertEquals("https://scontent.cdninstagram.com/v/escaped.jpg", escapedParsed?.items?.single()?.url)
    }

    @Test
    fun authorizedWebApiFallsBackToQueryEndpointAndIgnoresBogusPageAppId() {
        val shortcode = "Dg2jcsluxzs"
        val expectedId = InstagramParsers.shortcodeToMediaId(shortcode)!!
        val server = MockWebServer()
        server.start()
        try {
            val base = server.url("/").toString().trimEnd('/')
            val apiAppIds = mutableListOf<String?>()
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val path = request.path.orEmpty()
                    return when {
                        path.startsWith("/p/$shortcode/") && !path.contains("__a=1") && !path.contains("embed") ->
                            MockResponse().setBody("""<html><head><script>{"appId":"111111111111111"}</script></head><body></body></html>""")
                        path == "/api/v1/media/$expectedId/info/" -> {
                            apiAppIds.add(request.getHeader("X-IG-App-ID"))
                            // Simulate HTML shell returned by /api/v1/media/info/
                            MockResponse().setBody("<html><body><div>Polaris shell</div></body></html>")
                        }
                        path == "/p/$shortcode/?__a=1&__d=dis" -> {
                            apiAppIds.add(request.getHeader("X-IG-App-ID"))
                            MockResponse().setBody(
                                """{"graphql":{"shortcode_media":{"__typename":"GraphImage","shortcode":"$shortcode","is_video":false,"display_url":"$base/fallback_photo.jpg"}}}""",
                            )
                        }
                        else -> MockResponse().setBody("<html></html>")
                    }
                }
            }
            val resolver = InstagramNativeResolver(SafeHttpClient(allowLoopbackForTesting = true), base)
            val result = resolver.resolve(
                ResolutionRequest(
                    url = "https://www.instagram.com/p/$shortcode/?dmpr=test",
                    platform = "instagram",
                    cookieHeader = "sessionid=valid; csrftoken=csrf_123",
                ),
            )
            assertEquals("AuthorizedWebApiStrategy", result.strategyUsed)
            assertEquals(MediaItemType.IMAGE, result.items.single().type)
            assertEquals("$base/fallback_photo.jpg", result.items.single().url)
            assertTrue(apiAppIds.all { it == INSTAGRAM_WEB_APP_ID })
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun authenticatedPostDefersOgImageUntilApiAndEmbedFailAndNeverSavesReelOgImage() {
        val server = MockWebServer()
        server.start()
        try {
            val base = server.url("/").toString().trimEnd('/')
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val path = request.path.orEmpty()
                    return when {
                        path.startsWith("/p/Dg2jcsluxzs/") && !path.contains("embed") && !path.contains("__a=1") ->
                            MockResponse().setBody(
                                """<html><head><meta property="og:image" content="$base/og_photo.jpg" /></head><body></body></html>""",
                            )
                        path.startsWith("/reel/ReelCover1/") && !path.contains("embed") && !path.contains("__a=1") ->
                            MockResponse().setBody(
                                """<html><head><meta property="og:image" content="$base/reel_cover.jpg" /></head><body></body></html>""",
                            )
                        else -> MockResponse().setBody("<html><body><div>Shell</div></body></html>")
                    }
                }
            }
            val resolver = InstagramNativeResolver(SafeHttpClient(allowLoopbackForTesting = true), base)

            val photoResult = resolver.resolve(
                ResolutionRequest(
                    url = "https://www.instagram.com/p/Dg2jcsluxzs/",
                    platform = "instagram",
                    cookieHeader = "sessionid=valid; csrftoken=csrf_123",
                ),
            )
            assertEquals(MediaItemType.IMAGE, photoResult.items.single().type)
            assertEquals("$base/og_photo.jpg", photoResult.items.single().url)

            // Reel MUST NEVER fall back to og:image cover
            try {
                resolver.resolve(
                    ResolutionRequest(
                        url = "https://www.instagram.com/reel/ReelCover1/",
                        platform = "instagram",
                        cookieHeader = "sessionid=valid; csrftoken=csrf_123",
                    ),
                )
                fail("Reel must not resolve cover og:image as photo")
            } catch (e: ResolverException) {
                assertEquals(DevwolfErrorCode.EXTRACTION_FAILED, e.errorCode)
            }
        } finally {
            server.shutdown()
        }
    }
}
