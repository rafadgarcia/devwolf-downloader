# Graph Report - Devwolf Downloader  (2026-12-14)

## Corpus Check
- 131 files · ~121,783 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 24 file(s) not represented in the graph (top: .xml 13, (none) 4, .properties 2)

## Summary
- 1865 nodes · 4305 edges · 112 communities (64 shown, 48 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 293 edges (avg confidence: 0.91)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4927900e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- InstagramParsers
- Fluxo reconstruído
- package.json
- InstagramSessionActivity.kt
- .redditMobileShareLinksSendHtmlAcceptExtractCanonicalAndNeverAppendJsonToSharePath
- DevwolfNativePlugin.kt
- ResolverException
- hybridOrchestrator.ts
- EngineRouter
- evidence/package.json
- verificar-erros.cjs
- DropLink — Downloader universal self-hosted
- MediaStoreHelper
- url.ts
- SafeHttpClient
- LocalEngineManager
- App.tsx
- compilerOptions
- api.ts
- TASKS.md — DropLink
- normalized_result
- with
- Corrigido
- HomeView.tsx
- Auditoria Diagnóstica `v3.0.0-rc.1` — Instagram (`CAPTCHA_REQUIRED`) e Reddit (`PRIVATE_MEDIA`)
- localQueue.ts
- .redditMobileShareLinksSendHtmlAcceptExtractCanonicalAndNeverAppendJsonToSharePath
- subject
- engine
- loaded
- raw_result
- compilerOptions
- ClipboardBubbleService.kt
- manifest
- provider
- SecureVault
- Rc3EnginesRegressionTest.kt
- Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais
- TwitterVideoRemuxer.java
- PerformanceAndErrorContractTest
- Changelog — Devwolf Downloader
- DevwolfDownloadService
- HistoryView.tsx
- sw.js
- UrlExtractor
- LocalEngineManager.kt
- .fromYtdlpOutput
- [Não lançado]
- .executeSinglePassYtdlp
- DevwolfErrorCode
- GalleryDlLocalResolver
- Test
- MemorySharedPreferences
- DECISIONS.md — Decisões Arquiteturais
- InstagramNativeResolver
- DevwolfDownloadService.kt
- .isAuthenticatedRedditCookie
- ThreadsNativeResolver
- .load
- DevwolfNativePlugin
- InMemorySharedPreferences
- LocalQueueStore
- .onCreate
- StatusModeProcessor
- WhatsAppStatusThumbnail.kt
- SafeHttpClient
- publish-release
- ClipboardBubbleService
- MainActivity.kt
- GalleryAndRemuxTest
- AppErrorBoundary
- 4. Invariantes de Segurança
- steps
- AppUpdateManagerTest.kt
- jobs
- .setNativePreferences
- [3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança
- DnrAndLocalResolversIntegrationTest.kt
- Dispatcher
- Dispatcher
- android-apk
- frontend-build-and-test
- [3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF
- BridgeStorageTest.kt
- StatusModeProcessorTest
- Atalhos Android: bolha de link e Status do WhatsApp
- env
- [3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube
- components
- [3.0.0-rc.4] — Redesign Rposty, Tema Roxo Glassmorphism, Thumbnails Nativas & Barra Roxa
- 5. Avaliação do `gallery-dl` Local no Android (`GalleryDlLocalResolver.kt`)

## God Nodes (most connected - your core abstractions)
1. `GalleryDlLocalResolver` - 68 edges
2. `DevwolfDownloadService` - 58 edges
3. `DevwolfNativePlugin` - 56 edges
4. `SecureVault` - 47 edges
5. `SafeHttpClient` - 46 edges
6. `InstagramParsers` - 41 edges
7. `DevwolfNativePlugin` - 39 edges
8. `ClipboardBubbleService` - 36 edges
9. `InstagramSessionActivity` - 33 edges
10. `ResolverException` - 33 edges

## Surprising Connections (you probably didn't know these)
- `Bolha flutuante` --references--> `ClipboardBubbleService`  [INFERRED]
  docs/ANDROID-QUICK-ACTIONS.md → android/app/src/main/java/com/devwolf/downloader/ClipboardBubbleService.kt
- `Adicionado` --references--> `DevwolfDownloadService`  [INFERRED]
  CHANGELOG.md → android/app/src/main/java/com/devwolf/downloader/DevwolfDownloadService.kt
- `Adicionado & Alterado` --references--> `InstagramSessionActivity`  [INFERRED]
  CHANGELOG.md → android/app/src/main/java/com/devwolf/downloader/InstagramSessionActivity.kt
- `4. Achados em Issues Upstream (`yt-dlp`, `gallery-dl`, `youtubedl-android`)` --references--> `LocalEngineManager`  [INFERRED]
  docs/diagnostics/rc1/reddit-audit.md → android/app/src/main/java/com/devwolf/downloader/LocalEngineManager.kt
- `1. Atualização do motor `yt-dlp`` --references--> `LocalEngineManager`  [INFERRED]
  docs/maintenance.md → android/app/src/main/java/com/devwolf/downloader/LocalEngineManager.kt

## Import Cycles
- None detected.

## Communities (112 total, 48 thin omitted)

### Community 0 - "InstagramParsers"
Cohesion: 0.10
Nodes (3): InstagramParsedMedia, InstagramParsers, InstagramParsersAndErrorTest

### Community 1 - "Fluxo reconstruído"
Cohesion: 0.07
Nodes (25): Evidência auxiliar e alcance, Fontes auxiliares selecionadas, Relação achado → evidência, Índice de evidências, Ferramentas, Metodologia e reprodução, O que não foi feito, Repetir a inspeção (+17 more)

### Community 2 - "package.json"
Cohesion: 0.06
Nodes (38): config, dependencies, @capacitor/android@^8.6.2, @capacitor/core@^8.6.2, lucide-react@^0.468.0, react@^18.3.1, react-dom@^18.3.1, devDependencies (+30 more)

### Community 3 - "InstagramSessionActivity.kt"
Cohesion: 0.06
Nodes (4): InstagramSessionActivity, OnBackPressedCallback, WebChromeClient, WebViewClient

### Community 4 - ".redditMobileShareLinksSendHtmlAcceptExtractCanonicalAndNeverAppendJsonToSharePath"
Cohesion: 0.15
Nodes (9): Rc1DiagnosticAuditTest, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher (+1 more)

### Community 6 - "ResolverException"
Cohesion: 0.22
Nodes (7): MediaResolver, ResolutionMetrics, ResolutionRequest, ResolutionResult, ResolverException, StrategyAttemptMetric, Módulos principais (`com.devwolf.downloader.resolvers`)

### Community 7 - "hybridOrchestrator.ts"
Cohesion: 0.17
Nodes (21): Adicionado, vitest@^2.1.8, ExecutionPlan, getPlatformEngineRoute(), PLATFORM_ROUTING_TABLE, selectExecutionPlan(), ALL_11_CODES, DevwolfErrorCode (+13 more)

### Community 8 - "EngineRouter"
Cohesion: 0.15
Nodes (8): DnrTelemetrySnapshot, EngineRoutePlan, EngineRouter, PlatformRouteCapability, EngineKind, DNR, GALLERY_DL_LOCAL, YT_DLP

### Community 9 - "evidence/package.json"
Cohesion: 0.13
Nodes (14): analysis_profile, authority, caller_input_path, confidence, environment, evidence_id, evidence_links, limitations (+6 more)

### Community 10 - "verificar-erros.cjs"
Cohesion: 0.13
Nodes (9): cases, matches, moduleObject, native, projectRequire, root, sandbox, source (+1 more)

### Community 11 - "DropLink — Downloader universal self-hosted"
Cohesion: 0.06
Nodes (32): 0. Instruções para o agente de desenvolvimento, 10. Segurança, privacidade e limites, 11. Estrutura de repositório sugerida, 12. Plano de implementação e entregáveis, 13. Critérios de aceitação, 14. Referências oficiais para implementação, 15. Instrução inicial para execução no Antigravity, 1. Visão do produto (+24 more)

### Community 12 - "MediaStoreHelper"
Cohesion: 0.17
Nodes (3): MediaStoreHelper, SavedMediaResult, StallTimeoutException

### Community 13 - "url.ts"
Cohesion: 0.12
Nodes (26): AddLinkModal(), AddLinkModalProps, HowToDownloadModal(), HowToDownloadModalProps, MultiUrlModal(), MultiUrlModalProps, ClipboardPermissionStatus, UseClipboardAutoDetectOptions (+18 more)

### Community 14 - "SafeHttpClient"
Cohesion: 0.06
Nodes (19): buildInitialCarouselItemsArray(), updateCarouselItemProgress(), HttpMediaDownloader, HttpDownloadProgress, HttpDownloadResult, MediaItemType, AUDIO, IMAGE (+11 more)

### Community 15 - "LocalEngineManager"
Cohesion: 0.21
Nodes (3): LocalEngineManager, Corrigido, Corrigido

### Community 16 - "App.tsx"
Cohesion: 0.11
Nodes (32): App(), generateIdempotencyKey(), VALID_TABS, Window, Header(), HeaderProps, NavTab, VIEW_TITLES (+24 more)

### Community 17 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleResolution, noEmit (+11 more)

### Community 18 - "api.ts"
Cohesion: 0.08
Nodes (40): APP_UPDATE_AUTO_CHECK_INTERVAL_MS, AppUpdatesSection(), AppUpdatesSectionProps, formatCheckTime(), shouldAutoCheckAppUpdate(), MediaThumbnailProps, ACCOUNT_PLATFORMS, ManagedAccountPlatform (+32 more)

### Community 19 - "TASKS.md — DropLink"
Cohesion: 0.15
Nodes (12): Etapa 10 — v3.0.0-rc.4: Redesign Rposty, Tema Roxo Glassmorphism & Thumbnails Nativas, Etapa 13 — Revisão de Consistência, Performance & Segurança (pós rc.6, não lançado), Etapa 14 — Atualização do app pelo GitHub Releases (não lançado), Etapa 16 — v3.0.0-rc.14, Etapa 1 — Fundação, Git e Contratos, Etapa 2 — Backend, Banco de Dados e Motores, Etapa 3 — Frontend, PWA e Experiência Mobile, Etapa 4 — Docker, Scripts de Operação e Documentação (+4 more)

### Community 20 - "normalized_result"
Cohesion: 0.20
Nodes (10): normalized_result, class_count, min_sdk, package_name, permissions, resource_count, signature_verification, target_sdk (+2 more)

### Community 21 - "with"
Cohesion: 0.18
Nodes (11): with, cache, cache-dependency-path, distribution, fetch-depth, java-version, name, node-version (+3 more)

### Community 22 - "Corrigido"
Cohesion: 0.17
Nodes (11): Corrigido, Alterações de Código Implementadas, 10. Correções Implementadas e Validadas na `v3.0.0-rc.2`, 2. Causas-Raiz Comprovadas, 3. Matriz de Diferenciação de Respostas HTTP do Reddit, 4. Achados em Issues Upstream (`yt-dlp`, `gallery-dl`, `youtubedl-android`), Auditoria Diagnóstica RC1 — Reddit (`PRIVATE_MEDIA` em Conteúdo Público), Causa-Raiz R1 — Mapeamento Incondicional de HTTP `403` para `PRIVATE_MEDIA` (`GalleryDlLocalResolver.kt:155-162`) (+3 more)

### Community 23 - "HomeView.tsx"
Cohesion: 0.10
Nodes (41): HeroActionsModal(), HeroActionsModalProps, HistoryViewProps, ACTIVE_STATUSES, fileToCarouselItem(), getAuthActionLabel(), getJobCarouselItems(), getJobThumbnail() (+33 more)

### Community 24 - "Auditoria Diagnóstica `v3.0.0-rc.1` — Instagram (`CAPTCHA_REQUIRED`) e Reddit (`PRIVATE_MEDIA`)"
Cohesion: 0.12
Nodes (15): 10. Correções Implementadas e Validadas na `v3.0.0-rc.2`, 1. Resumo Executivo dos Resultados Físicos (`v3.0.0-rc.1`), 2. Investigação 1: Falsos Positivos de `CAPTCHA_REQUIRED` no Instagram, 4. Investigação 3: Interrupção Prematura das Estratégias do DNR e Fallback, 5. Investigação 4: Recomparação Detalhada com Evidências do Rposty (REA/JADX), 6. Investigação 5: Classificação Incorreta de `PRIVATE_MEDIA` no Reddit, 7. Investigação 6: Issues Recentes Upstream (`yt-dlp`, `gallery-dl`, `youtubedl-android`), 8. Investigação 7: Testes Reproduzíveis de Diagnóstico (`Rc1DiagnosticAuditTest.kt`) (+7 more)

### Community 25 - "localQueue.ts"
Cohesion: 0.16
Nodes (32): HistoryView(), ACTIVE_LOCAL_STATUSES, applyLocalProgressToJob(), asString(), cleanNullableString(), clearAllLocalJobs(), createInitialLocalJob(), extractJobMediaLocations() (+24 more)

### Community 28 - ".redditMobileShareLinksSendHtmlAcceptExtractCanonicalAndNeverAppendJsonToSharePath"
Cohesion: 0.11
Nodes (7): AppUpdateManager, AppVersion, CleanupSummary, ReleaseAsset, ReleaseInfo, HttpTextResponse, AppUpdateManagerTest

### Community 29 - "subject"
Cohesion: 0.29
Nodes (7): sha256, subject, architecture, digest, format, local_path, name

### Community 30 - "engine"
Cohesion: 0.29
Nodes (7): artifact_sha256, heap_limit_mib, name, source_revision, version, worker_count, engine

### Community 31 - "loaded"
Cohesion: 0.29
Nodes (7): apk_path, class_count, resource_count, resources, state, threads, loaded

### Community 32 - "raw_result"
Cohesion: 0.29
Nodes (7): raw_result, bridge_sha256, calls, jar_sha256, server, name, version

### Community 33 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, allowSyntheticDefaultImports, composite, module, moduleResolution, skipLibCheck, strict, include

### Community 35 - "manifest"
Cohesion: 0.50
Nodes (4): reported_total_bytes, status, text, manifest

### Community 37 - "provider"
Cohesion: 0.50
Nodes (4): provider, id, name, version

### Community 38 - "SecureVault"
Cohesion: 0.11
Nodes (8): SecureVault, StoredPlatformSession, 3. Suporte Nativo ao Threads (`threads.com` & `threads.net`) e Avaliação de `tribixbite/yt-dlp-threads`, 4. Cofre Multi-Plataforma (`SecureVault.kt`) e Autenticação Oficial do Reddit, Arquitetura Multi-Plataforma (`SecureVault.kt`), Arquitetura Reddit Data API / OAuth2 & Conformidade de Política, Auditoria Técnica e Arquitetura `v3.0.0-rc.3`, Avaliação do `tribixbite/yt-dlp-threads`

### Community 40 - "Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais"
Cohesion: 0.25
Nodes (7): 1. Visão Geral e Separação de Responsabilidades, 2. Contrato de Erros Estruturados (`DevwolfErrorCode`), 3. Estratégias Isoladas do Instagram (DNR), 6. Tabela Central de Roteamento (`EngineRouter.kt`), Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais, Carrosséis Individuais (Sem `.zip`), Regra de Ouro contra Falsos Positivos

### Community 43 - "Changelog — Devwolf Downloader"
Cohesion: 0.10
Nodes (21): [1.0.0] — Fase 1: Baseline Self-Hosted PWA, [2.0.0] — Fase 2: App Híbrido Android, [3.0.0] — Fase 3: Android 100% Local, DNR Instagram, Carrosséis Individuais & Otimização, [3.0.0-rc.11] — Miniaturas dos Status do WhatsApp, [3.0.0-rc.13] — Robustez da ponte Android e polimento da interface, [3.0.0-rc.14] — Contas simplificadas, limpeza de APKs e avisos temporários, [3.0.0-rc.15] — Segurança e experiência de download, [3.0.0-rc.2] — Correções de Diagnóstico RC1 (Instagram & Reddit) (+13 more)

### Community 44 - "DevwolfDownloadService"
Cohesion: 0.16
Nodes (6): DevwolfDownloadService, PreparedLocalFile, YtdlpExecutionOutcome, YtdlpMetadata, 1. Fluxo de Execução Atual (Passo a Passo), Etapa 11 — v3.0.0-rc.5: Estabilização R8/yt-dlp, FFmpeg, Botão Voltar, Polimento UI & Navegador OAuth

### Community 45 - "HistoryView.tsx"
Cohesion: 0.16
Nodes (16): canRetry(), PLATFORM_FILTERS, toCarouselItem(), WhatsAppIcon(), WhatsAppIconProps, DownloadButton(), DownloadButtonProps, StatusPreview() (+8 more)

### Community 50 - ".fromYtdlpOutput"
Cohesion: 0.17
Nodes (4): ErrorClassifier, 2. TikTok: Causa Raiz de `EXTRACTOR_OUTDATED` e Correção (`ResolverContract.kt`, `UrlExtractor.kt`), Causa Raiz Comprovada, Correções Implementadas

### Community 51 - "[Não lançado]"
Cohesion: 0.40
Nodes (5): Alterado, CI, Corrigido, [Não lançado], Removido

### Community 52 - ".executeSinglePassYtdlp"
Cohesion: 0.17
Nodes (4): AggregatedProgress, ProgressParseResult, YtdlpFailureException, YtdlpProgressAggregator

### Community 53 - "DevwolfErrorCode"
Cohesion: 0.17
Nodes (12): DevwolfErrorCode, AUTH_REQUIRED, CANCELLED, CAPTCHA_REQUIRED, EXTRACTION_FAILED, EXTRACTOR_OUTDATED, MEDIA_UNAVAILABLE, NETWORK_ERROR (+4 more)

### Community 54 - "GalleryDlLocalResolver"
Cohesion: 0.11
Nodes (10): GalleryDlLocalResolver, Image, LocalGalleryCapabilities, PinterestApiMedia, PinterestApiParse, Video, YouTubePost, 1. Pinterest: Correção de Pins de Vídeo (`GalleryDlLocalResolver.kt` & `HttpMediaDownloader.kt`) (+2 more)

### Community 60 - "DECISIONS.md — Decisões Arquiteturais"
Cohesion: 0.04
Nodes (43): 10. Devwolf Native Resolver (DNR) e Resolvedores Locais Kotlin, 11. Taxonomia Estruturada de 11 Códigos de Erro e Separação de Warnings, 12. Entrega Individual de Carrosséis no MediaStore, 13. Redução de APK via ABI Splits + R8 e Continuidade de Assinatura, 14. Repositório Público e Atualização pelo App (GitHub Releases), 15. Assinatura de Release Somente no CI Confiável, 16. Remoção do Modo Status (WhatsApp), 17. Preferências Aplicadas pelo Android (+35 more)

### Community 61 - "InstagramNativeResolver"
Cohesion: 0.28
Nodes (4): InstagramNativeResolver, InstagramPageContext, ParsedInstagramUrl, Etapa 8 — v3.0.0-rc.2: Correções Instagram (DNR/CAPTCHA) & Reddit (403/Share Links)

### Community 63 - ".isAuthenticatedRedditCookie"
Cohesion: 0.21
Nodes (8): StoredInstagramSession, [3.0.0-rc.6] — Deduplicação com Verificação na Galeria, Limpeza de Histórico, Login Direto Reddit/SPA & Ícones SVG, Adicionado, Corrigido & Alterado, 3. Investigação 2: Uso da Sessão Autenticada do Instagram pelo DNR, Lacunas na Estratégia 3 (`AuthorizedWebApiStrategy`) e Extração de `media_id`, Rastreamento Completo da Cadeia de Sessão, Etapa 12 — v3.0.0-rc.6: Deduplicação com Galeria, Limpeza de Histórico, Login Direto SPA & Ícones SVG

### Community 64 - "ThreadsNativeResolver"
Cohesion: 0.07
Nodes (15): NotificationActionReceiver, ThreadsNativeResolver, ThreadsParsedMedia, InstagramUrlKind, POST, REEL, SHARE, STORIES (+7 more)

### Community 65 - ".load"
Cohesion: 0.18
Nodes (4): CleanupResult, JobWorkspaces, JobWorkspacesTest, Etapa 19 — Ajustes funcionais, limpeza e polimento (não lançado)

### Community 67 - "InMemorySharedPreferences"
Cohesion: 0.09
Nodes (5): InMemorySharedPreferences, Editor, Rc3EnginesRegressionTest, Dispatcher, REMOVED

### Community 74 - "publish-release"
Cohesion: 0.17
Nodes (12): cancel-in-progress, group, GH_TOKEN, VERSION_NAME, publish-release, contents, concurrency, env (+4 more)

### Community 83 - "AppErrorBoundary"
Cohesion: 0.20
Nodes (4): AppErrorBoundary, Props, RECOVERABLE_STORAGE_KEYS, State

### Community 84 - "4. Invariantes de Segurança"
Cohesion: 0.20
Nodes (9): 1. Regras Gerais e Idioma, 2. Matriz de Propriedade de Arquivos (Fase 3), 3. Contratos Entre Motores, Bridge Nativo (`DevwolfNative`) e UI, 4. Invariantes de Segurança, AGENTS.md — Devwolf Downloader (`com.devwolf.downloader`), Bridge `DevwolfNative` e Telemetria Local, Carrosséis Individuais & MediaStore, Roteamento de Motores (`EngineRouter`) (+1 more)

### Community 85 - "steps"
Cohesion: 0.36
Nodes (9): steps, steps, steps, id, name, run, shell, uses (+1 more)

### Community 88 - "jobs"
Cohesion: 0.25
Nodes (7): jobs, name, branches, tags, True, pull_request, push

### Community 91 - "[3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança"
Cohesion: 0.40
Nodes (5): [3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança, Adicionado, Alterado, Corrigido, Performance

### Community 96 - "android-apk"
Cohesion: 0.33
Nodes (6): name, needs, outputs, runs-on, android-apk, version-name

### Community 97 - "frontend-build-and-test"
Cohesion: 0.33
Nodes (6): run, defaults, name, runs-on, frontend-build-and-test, working-directory

### Community 98 - "[3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF"
Cohesion: 0.67
Nodes (3): [3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF, Alterado, Corrigido

### Community 103 - "Atalhos Android: bolha de link e Status do WhatsApp"
Cohesion: 0.40
Nodes (4): Atalhos Android: bolha de link e Status do WhatsApp, Bolha flutuante, Implementação e validação, Importar Status

### Community 104 - "env"
Cohesion: 0.40
Nodes (5): ANDROID_RELEASE_KEY_ALIAS, ANDROID_RELEASE_KEY_PASSWORD, ANDROID_RELEASE_KEYSTORE_BASE64, ANDROID_RELEASE_STORE_PASSWORD, env

### Community 105 - "[3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube"
Cohesion: 0.50
Nodes (4): [3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube, Adicionado, Alterado, Corrigido

### Community 106 - "components"
Cohesion: 0.50
Nodes (4): items, limitations, status, components

### Community 107 - "[3.0.0-rc.4] — Redesign Rposty, Tema Roxo Glassmorphism, Thumbnails Nativas & Barra Roxa"
Cohesion: 0.67
Nodes (3): [3.0.0-rc.4] — Redesign Rposty, Tema Roxo Glassmorphism, Thumbnails Nativas & Barra Roxa, Adicionado, Alterado

### Community 108 - "5. Avaliação do `gallery-dl` Local no Android (`GalleryDlLocalResolver.kt`)"
Cohesion: 0.67
Nodes (3): 5. Avaliação do `gallery-dl` Local no Android (`GalleryDlLocalResolver.kt`), Análise do Runtime Python Embutido (`youtubedl-android:0.18.1`), Solução Adotada: Resolvedores Estruturados Nativos em Kotlin

## Knowledge Gaps
- **26 isolated node(s):** `REEL`, `POST`, `TV`, `STORIES`, `SHARE` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 507 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Corrigido` connect `LocalEngineManager` to `.load`, `Changelog — Devwolf Downloader`, `DevwolfDownloadService`, `.executeSinglePassYtdlp`, `localQueue.ts`?**
  _High betweenness centrality (0.205) - this node is a cross-community bridge._
- **Are the 13 inferred relationships involving `GalleryDlLocalResolver` (e.g. with `Roteamento de Motores (`EngineRouter`)` and `.redditClassifiesFastly403WafAsRecoverableExtractionFailedAndRealPrivateAsTerminal()`) actually correct?**
  _`GalleryDlLocalResolver` has 13 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REEL`, `POST`, `TV` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InstagramParsers` be split into smaller, more focused modules?**
  _Cohesion score 0.10437710437710437 - nodes in this community are weakly interconnected._
- **Why does `cleanNullableString()` connect `localQueue.ts` to `HistoryView.tsx`, `LocalEngineManager`?**
  _High betweenness centrality (0.201) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `DevwolfDownloadService` (e.g. with `Adicionado` and `Corrigido`) actually correct?**
  _`DevwolfDownloadService` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `Fluxo reconstruído` be split into smaller, more focused modules?**
  _Cohesion score 0.07389162561576355 - nodes in this community are weakly interconnected._