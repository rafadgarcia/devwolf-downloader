# Graph Report - devwolf-downloader  (2026-11-30)

## Corpus Check
- 124 files · ~115,560 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 23 file(s) not represented in the graph (top: .xml 13, (none) 4, .properties 2)

## Summary
- 1767 nodes · 4132 edges · 103 communities (62 shown, 41 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 279 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cc4ea0eb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- InstagramParsers
- EVIDENCIAS.md
- frontend/package.json
- InstagramNativeResolver
- .guessImageMime
- ResolverException
- errorContract.ts
- EngineRouter
- evidence/package.json
- verificar-erros.cjs
- DropLink — Downloader universal self-hosted
- MediaStoreHelper
- url.ts
- ResolvedMediaItem
- LocalEngineManager
- App.tsx
- compilerOptions
- api.ts
- TASKS.md — Devwolf Downloader
- normalized_result
- with
- GalleryDlLocalResolver
- HistoryView.tsx
- localQueue.ts
- PerformanceAndErrorContractTest.kt
- AppUpdateManager
- subject
- engine
- loaded
- raw_result
- compilerOptions
- App
- manifest
- SafeHttpClient
- provider
- SecureVault
- ReviewFixesRegressionTest
- Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais
- InstagramUrlKind
- PerformanceAndErrorContractTest
- Changelog — Devwolf Downloader
- DevwolfDownloadService
- AppUpdatesSection.tsx
- sw.js
- UrlExtractor
- InstagramSessionActivity
- .buildYoutubeDlRequest
- .fromYtdlpOutput
- [3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube
- SharedPreferences
- DevwolfErrorCode
- GalleryDlLocalResolver.kt
- MemorySharedPreferences
- DECISIONS.md — Decisões Arquiteturais
- 2. Problemas comuns
- DevwolfNativePlugin
- SafeHttpClient.kt
- ThreadsNativeResolver
- DevwolfNativePlugin
- InMemorySharedPreferences
- LocalQueueStore
- YouTubeImagesTest
- UrlExtractor.kt
- .onCreate
- PerformanceTracker
- Editor
- DevwolfDownloadService.kt
- WebViewClient
- AppErrorBoundary
- 4. Invariantes de Segurança
- MainActivity
- Fluxo reconstruído
- uri
- Engenharia reversa do Rposty e comparação com Devwolf Downloader
- Devwolf Downloader (`com.devwolf.downloader`)
- [3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança
- Guia de Manutenção — Devwolf Downloader (Android `v3.x`)
- Metodologia e reprodução
- DownloadCarouselState.kt
- .registerHardwareBackHandler
- Auditoria Técnica e Arquitetura `v3.0.0-rc.3`
- [3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF

## God Nodes (most connected - your core abstractions)
1. `GalleryDlLocalResolver` - 67 edges
2. `DevwolfDownloadService` - 58 edges
3. `DevwolfNativePlugin` - 55 edges
4. `SecureVault` - 47 edges
5. `SafeHttpClient` - 43 edges
6. `App()` - 39 edges
7. `DevwolfNativePlugin` - 38 edges
8. `ClipboardBubbleService` - 36 edges
9. `ResolverException` - 33 edges
10. `InstagramSessionActivity` - 32 edges

## Surprising Connections (you probably didn't know these)
- `Adicionado` --references--> `DevwolfDownloadService`  [INFERRED]
  CHANGELOG.md → android/app/src/main/java/com/devwolf/downloader/DevwolfDownloadService.kt
- `Causa-Raiz R2 — Cabeçalhos Propensos a Bloqueio Fastly/WAF e Omissão de Cookie (`GalleryDlLocalResolver.kt:125-128`)` --references--> `DevwolfDownloadService`  [INFERRED]
  docs/diagnostics/rc1/reddit-audit.md → android/app/src/main/java/com/devwolf/downloader/DevwolfDownloadService.kt
- `Adicionado & Alterado` --references--> `InstagramSessionActivity`  [INFERRED]
  CHANGELOG.md → android/app/src/main/java/com/devwolf/downloader/InstagramSessionActivity.kt
- `4. Achados em Issues Upstream (`yt-dlp`, `gallery-dl`, `youtubedl-android`)` --references--> `LocalEngineManager`  [INFERRED]
  docs/diagnostics/rc1/reddit-audit.md → android/app/src/main/java/com/devwolf/downloader/LocalEngineManager.kt
- `1. Atualização do motor `yt-dlp`` --references--> `LocalEngineManager`  [INFERRED]
  docs/maintenance.md → android/app/src/main/java/com/devwolf/downloader/LocalEngineManager.kt

## Import Cycles
- None detected.

## Communities (103 total, 41 thin omitted)

### Community 0 - "InstagramParsers"
Cohesion: 0.11
Nodes (4): InstagramParsedMedia, InstagramParsers, InstagramParsersAndErrorTest, PinterestApiAndInstagramStoriesTest

### Community 1 - "EVIDENCIAS.md"
Cohesion: 0.28
Nodes (5): Evidência auxiliar e alcance, Fontes auxiliares selecionadas, Relação achado → evidência, Índice de evidências, Investigação Rposty / Instagram

### Community 2 - "frontend/package.json"
Cohesion: 0.06
Nodes (39): config, dependencies, @capacitor/android@^8.6.2, @capacitor/cli@^8.6.2, @capacitor/core@^8.6.2, lucide-react@^0.468.0, react@^18.3.1, react-dom@^18.3.1 (+31 more)

### Community 4 - "InstagramNativeResolver"
Cohesion: 0.15
Nodes (9): InstagramNativeResolver, InstagramPageContext, DnrAndLocalResolversIntegrationTest, Rc1DiagnosticAuditTest, 2. Investigação 1: Falsos Positivos de `CAPTCHA_REQUIRED` no Instagram, Localização Exata, Mecanismo da Falha (Comprovado), Resultados dos Testes (`v3.0.0-rc.2`) (+1 more)

### Community 5 - ".guessImageMime"
Cohesion: 0.24
Nodes (3): 1. Pinterest: Correção de Pins de Vídeo (`GalleryDlLocalResolver.kt` & `HttpMediaDownloader.kt`), Causa Raiz Comprovada (`v3.0.0-rc.2`), Correções Implementadas

### Community 6 - "ResolverException"
Cohesion: 0.24
Nodes (8): MediaResolver, ResolutionMetrics, ResolutionRequest, ResolutionResult, ResolverException, StrategyAttemptMetric, ParsedInstagramUrl, Módulos principais (`com.devwolf.downloader.resolvers`)

### Community 7 - "errorContract.ts"
Cohesion: 0.28
Nodes (13): Adicionado, ALL_11_CODES, DevwolfErrorCode, DEVWOLF_ERROR_CONTRACT, ErrorContractEntry, getAuthRequiredMessageForPlatform(), getDisplayErrorMessage(), getErrorContract() (+5 more)

### Community 8 - "EngineRouter"
Cohesion: 0.09
Nodes (20): DnrTelemetrySnapshot, EngineRoutePlan, EngineRouter, PlatformRouteCapability, EngineKind, DNR, GALLERY_DL_LOCAL, YT_DLP (+12 more)

### Community 9 - "evidence/package.json"
Cohesion: 0.13
Nodes (14): analysis_profile, authority, caller_input_path, confidence, environment, evidence_id, evidence_links, limitations (+6 more)

### Community 10 - "verificar-erros.cjs"
Cohesion: 0.10
Nodes (14): cases, { createRequire }, crypto, fs, matches, moduleObject, native, path (+6 more)

### Community 11 - "DropLink — Downloader universal self-hosted"
Cohesion: 0.06
Nodes (32): 0. Instruções para o agente de desenvolvimento, 10. Segurança, privacidade e limites, 11. Estrutura de repositório sugerida, 12. Plano de implementação e entregáveis, 13. Critérios de aceitação, 14. Referências oficiais para implementação, 15. Instrução inicial para execução no Antigravity, 1. Visão do produto (+24 more)

### Community 12 - "MediaStoreHelper"
Cohesion: 0.05
Nodes (12): PreparedLocalFile, MediaStoreHelper, SavedMediaResult, MediaProbeInfo, ProcessedMediaItem, StatusModeProcessor, createWhatsAppStatusThumbnail(), scaleStatusThumbnail() (+4 more)

### Community 13 - "url.ts"
Cohesion: 0.12
Nodes (25): MultiUrlModalProps, ClipboardPermissionStatus, useClipboardAutoDetect(), UseClipboardAutoDetectOptions, ExecutionPlan, ExecutionPlanOptions, getPlatformEngineRoute(), PLATFORM_ROUTING_TABLE (+17 more)

### Community 14 - "ResolvedMediaItem"
Cohesion: 0.16
Nodes (9): HttpMediaDownloader, HttpDownloadProgress, HttpDownloadResult, MediaItemType, AUDIO, IMAGE, VIDEO, ResolvedMediaItem (+1 more)

### Community 16 - "App.tsx"
Cohesion: 0.09
Nodes (26): VALID_TABS, Window, AddLinkModal(), handleKeyDown(), handleSubmit(), Header(), closeMenu(), handleMenuAction() (+18 more)

### Community 17 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleResolution, noEmit (+11 more)

### Community 18 - "api.ts"
Cohesion: 0.07
Nodes (36): AddLinkModalProps, EnginesView(), EnginesViewProps, ACCOUNT_PLATFORMS, ManagedAccountPlatform, SettingsAccountsSection(), SettingsAccountsSectionProps, SettingsView() (+28 more)

### Community 19 - "TASKS.md — Devwolf Downloader"
Cohesion: 0.12
Nodes (16): Etapa 10 — v3.0.0-rc.4: Redesign Rposty, Tema Roxo Glassmorphism & Thumbnails Nativas, Etapa 11 — v3.0.0-rc.5: Estabilização R8/yt-dlp, FFmpeg, Botão Voltar, Polimento UI & Navegador OAuth, Etapa 12 — v3.0.0-rc.6: Deduplicação com Galeria, Limpeza de Histórico, Login Direto SPA & Ícones SVG, Etapa 13 — Revisão de Consistência, Performance & Segurança (pós rc.6, não lançado), Etapa 14 — Atualização do app pelo GitHub Releases (não lançado), Etapa 15 — v3.0.0-rc.12, Etapa 16 — Revisão e polimento, Etapa 1 — Fundação, Git e Contratos (+8 more)

### Community 20 - "normalized_result"
Cohesion: 0.14
Nodes (14): items, limitations, status, normalized_result, class_count, components, min_sdk, package_name (+6 more)

### Community 21 - "with"
Cohesion: 0.06
Nodes (38): name, needs, runs-on, steps, run, ANDROID_RELEASE_KEY_ALIAS, ANDROID_RELEASE_KEY_PASSWORD, ANDROID_RELEASE_KEYSTORE_BASE64 (+30 more)

### Community 22 - "GalleryDlLocalResolver"
Cohesion: 0.13
Nodes (12): GalleryDlLocalResolver, Corrigido, 10. Correções Implementadas e Validadas na `v3.0.0-rc.2`, 2. Causas-Raiz Comprovadas, 3. Matriz de Diferenciação de Respostas HTTP do Reddit, 4. Achados em Issues Upstream (`yt-dlp`, `gallery-dl`, `youtubedl-android`), Auditoria Diagnóstica RC1 — Reddit (`PRIVATE_MEDIA` em Conteúdo Público), Causa-Raiz R1 — Mapeamento Incondicional de HTTP `403` para `PRIVATE_MEDIA` (`GalleryDlLocalResolver.kt:155-162`) (+4 more)

### Community 23 - "HistoryView.tsx"
Cohesion: 0.10
Nodes (39): HeroActionsModal(), HeroActionsModalProps, HistoryViewProps, PLATFORM_FILTERS, ACTIVE_STATUSES, fileToCarouselItem(), getAuthActionLabel(), getJobCarouselItems() (+31 more)

### Community 25 - "localQueue.ts"
Cohesion: 0.12
Nodes (37): handleCancelJob(), HistoryView(), handleClearAllHistory(), handleDelete(), toCarouselItem(), TERMINAL_STATES, useJobProgress(), ACTIVE_LOCAL_STATUSES (+29 more)

### Community 27 - "PerformanceAndErrorContractTest.kt"
Cohesion: 0.06
Nodes (13): Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher, Dispatcher (+5 more)

### Community 28 - "AppUpdateManager"
Cohesion: 0.13
Nodes (5): AppUpdateManager, AppVersion, ReleaseAsset, ReleaseInfo, AppUpdateManagerTest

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

### Community 34 - "App"
Cohesion: 0.17
Nodes (18): App(), handleOnboardingChoice(), handleOpenAddLinkModal(), handleUpdateSettings(), generateIdempotencyKey(), saveLocalSettings(), buildFingerprint(), clearActiveJobById() (+10 more)

### Community 35 - "manifest"
Cohesion: 0.50
Nodes (4): reported_total_bytes, status, text, manifest

### Community 36 - "SafeHttpClient"
Cohesion: 0.21
Nodes (5): SafeHttpClient, [3.0.0] — Fase 3: Android 100% Local, DNR Instagram, Carrosséis Individuais & Otimização, Adicionado, Alterado, 4. Sessão Opcional via WebView e Cofre Criptografado

### Community 37 - "provider"
Cohesion: 0.50
Nodes (4): provider, id, name, version

### Community 38 - "SecureVault"
Cohesion: 0.14
Nodes (7): SecureVault, StoredInstagramSession, StoredPlatformSession, Rastreamento Completo da Cadeia de Sessão, 4. Cofre Multi-Plataforma (`SecureVault.kt`) e Autenticação Oficial do Reddit, Arquitetura Multi-Plataforma (`SecureVault.kt`), Arquitetura Reddit Data API / OAuth2 & Conformidade de Política

### Community 40 - "Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais"
Cohesion: 0.18
Nodes (10): 1. Visão Geral e Separação de Responsabilidades, 2. Contrato de Erros Estruturados (`DevwolfErrorCode`), 3. Estratégias Isoladas do Instagram (DNR), 5. Avaliação do `gallery-dl` Local no Android (`GalleryDlLocalResolver.kt`), 6. Tabela Central de Roteamento (`EngineRouter.kt`), Análise do Runtime Python Embutido (`youtubedl-android:0.18.1`), Arquitetura do Devwolf Native Resolver (DNR) e Motores Locais, Carrosséis Individuais (Sem `.zip`) (+2 more)

### Community 41 - "InstagramUrlKind"
Cohesion: 0.18
Nodes (7): InstagramUrlKind, POST, REEL, SHARE, STORIES, TV, UNKNOWN

### Community 42 - "PerformanceAndErrorContractTest"
Cohesion: 0.20
Nodes (3): PerformanceAndErrorContractTest, 10. Correções Implementadas e Validadas na `v3.0.0-rc.2`, Validação Automatizada (`v3.0.0-rc.2`)

### Community 43 - "Changelog — Devwolf Downloader"
Cohesion: 0.12
Nodes (17): [1.0.0] — Fase 1: Baseline Self-Hosted PWA, [2.0.0] — Fase 2: App Híbrido Android, [3.0.0-rc.11] — Miniaturas dos Status do WhatsApp, [3.0.0-rc.2] — Correções de Diagnóstico RC1 (Instagram & Reddit), [3.0.0-rc.3] — Pinterest Vídeo, TikTok `yt-dlp`, Threads Nativo, Contas Multiplataforma & Diagnóstico Completo, [3.0.0-rc.5] — Correção R8 `yt-dlp`, FFmpeg/Downloads, Navegação Botão Voltar, Polimento UI & OAuth no Navegador, [3.0.0-rc.8] — Atalho para a Pasta Padrão de Status, [3.0.0-rc.9] — Correções na Bolha, Status e Pinterest (+9 more)

### Community 44 - "DevwolfDownloadService"
Cohesion: 0.12
Nodes (8): DevwolfDownloadService, AggregatedProgress, ProgressParseResult, YtdlpExecutionOutcome, YtdlpFailureException, YtdlpMetadata, YtdlpProgressAggregator, 1. Fluxo de Execução Atual (Passo a Passo)

### Community 45 - "AppUpdatesSection.tsx"
Cohesion: 0.16
Nodes (12): APP_UPDATE_AUTO_CHECK_INTERVAL_MS, AppUpdatesSection(), AppUpdatesSectionProps, formatCheckTime(), shouldAutoCheckAppUpdate(), SettingsViewProps, AppUpdateProgressEvent, AppUpdateState (+4 more)

### Community 49 - ".buildYoutubeDlRequest"
Cohesion: 0.25
Nodes (3): [3.0.0-rc.6] — Deduplicação com Verificação na Galeria, Limpeza de Histórico, Login Direto Reddit/SPA & Ícones SVG, Adicionado, Corrigido & Alterado

### Community 50 - ".fromYtdlpOutput"
Cohesion: 0.24
Nodes (4): ErrorClassifier, 2. TikTok: Causa Raiz de `EXTRACTOR_OUTDATED` e Correção (`ResolverContract.kt`, `UrlExtractor.kt`), Causa Raiz Comprovada, Correções Implementadas

### Community 51 - "[3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube"
Cohesion: 0.50
Nodes (4): [3.0.0-rc.12] — Bolha flutuante, Pinterest, Instagram e imagens do YouTube, Adicionado, Alterado, Corrigido

### Community 53 - "DevwolfErrorCode"
Cohesion: 0.15
Nodes (12): DevwolfErrorCode, AUTH_REQUIRED, CANCELLED, CAPTCHA_REQUIRED, EXTRACTION_FAILED, EXTRACTOR_OUTDATED, MEDIA_UNAVAILABLE, NETWORK_ERROR (+4 more)

### Community 54 - "GalleryDlLocalResolver.kt"
Cohesion: 0.15
Nodes (6): LocalGalleryCapabilities, PinterestApiMedia, Image, Video, PinterestApiParse, YouTubePost

### Community 60 - "DECISIONS.md — Decisões Arquiteturais"
Cohesion: 0.14
Nodes (14): 10. Devwolf Native Resolver (DNR) e Resolvedores Locais Kotlin, 11. Taxonomia Estruturada de 11 Códigos de Erro e Separação de Warnings, 12. Entrega Individual de Carrosséis no MediaStore, 13. Redução de APK via ABI Splits + R8 e Continuidade de Assinatura, 1. API FastAPI + Fila SQLite WAL + Worker Separado, 2. Progresso via SSE com Fallback para Polling, 3. Autenticação Pessoal com Argon2id, Sessão em Cookie e CSRF, 4. Proteção SSRF e Roteamento Explícito por Domínio (+6 more)

### Community 61 - "2. Problemas comuns"
Cohesion: 0.17
Nodes (11): 1. Limitações reais (comportamento esperado), 2. Problemas comuns, Atualizações do app (Ajustes → Atualizações), Diagnóstico de Problemas — Devwolf Downloader (Android `v3.x`), Download fica em "Na fila…", "Download interrompido pelo sistema", Exportar diagnóstico, "FFmpeg indisponível no dispositivo" (+3 more)

### Community 63 - "SafeHttpClient.kt"
Cohesion: 0.18
Nodes (3): HttpTextResponse, EventListener, EventListener

### Community 70 - "UrlExtractor.kt"
Cohesion: 0.20
Nodes (5): ParsedThreadsUrl, ThreadsUrlKind, POST, SHORTLINK, UNKNOWN

### Community 73 - "PerformanceTracker"
Cohesion: 0.19
Nodes (3): PerformanceTracker, JobPerformanceRecord, Alterações de Código Implementadas

### Community 79 - "DevwolfDownloadService.kt"
Cohesion: 0.05
Nodes (7): ClipboardBubbleService, BubbleTouchListener, ViewOutlineProvider, Atalhos Android: bolha de link e Status do WhatsApp, Bolha flutuante, Implementação e validação, Importar Status

### Community 83 - "AppErrorBoundary"
Cohesion: 0.20
Nodes (4): AppErrorBoundary, Props, RECOVERABLE_STORAGE_KEYS, State

### Community 84 - "4. Invariantes de Segurança"
Cohesion: 0.22
Nodes (9): 1. Regras Gerais e Idioma, 2. Matriz de Propriedade de Arquivos (Fase 3), 3. Contratos Entre Motores, Bridge Nativo (`DevwolfNative`) e UI, 4. Invariantes de Segurança, AGENTS.md — Devwolf Downloader (`com.devwolf.downloader`), Bridge `DevwolfNative` e Telemetria Local, Carrosséis Individuais & MediaStore, Roteamento de Motores (`EngineRouter`) (+1 more)

### Community 86 - "Fluxo reconstruído"
Cohesion: 0.25
Nodes (8): 1. Entrada e seleção do post, 2. Obtenção de página e alternativas, 3. Parsers específicos de Instagram, 4. Consultas diretas e contexto anônimo, 5. Login e sessão, 6. Vídeos, fotos e carrosséis, 7. Servidores externos, Fluxo reconstruído

### Community 89 - "Engenharia reversa do Rposty e comparação com Devwolf Downloader"
Cohesion: 0.29
Nodes (7): Aplicação recomendada ao Devwolf, Cobertura e pendências, Comparação com o projeto lido, Conclusão, Engenharia reversa do Rposty e comparação com Devwolf Downloader, Identidade e limites do material, Problemas identificados na leitura do Devwolf

### Community 90 - "Devwolf Downloader (`com.devwolf.downloader`)"
Cohesion: 0.29
Nodes (7): Android (JDK 21 + Android SDK 36), Desenvolvimento Local e Testes, Devwolf Downloader (`com.devwolf.downloader`), Documentação Adicional, Frontend (Node 24+), Principais Recursos (`v3.0.0`), Tamanhos de APK & Compatibilidade

### Community 91 - "[3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança"
Cohesion: 0.33
Nodes (6): [3.0.0-rc.7] — Atualizações no App, Ações Rápidas e Revisão de Segurança, Adicionado, Alterado, Corrigido, Performance, Segurança

### Community 92 - "Guia de Manutenção — Devwolf Downloader (Android `v3.x`)"
Cohesion: 0.33
Nodes (6): 1. Atualização do motor `yt-dlp`, 2. Fila, histórico e arquivos temporários, 3. Build e assinatura de release, 4. Versionamento, 5. Publicação de releases para a atualização no app, Guia de Manutenção — Devwolf Downloader (Android `v3.x`)

### Community 94 - "Metodologia e reprodução"
Cohesion: 0.40
Nodes (5): Ferramentas, Metodologia e reprodução, O que não foi feito, Repetir a inspeção, Sequência executada

### Community 97 - "Auditoria Técnica e Arquitetura `v3.0.0-rc.3`"
Cohesion: 0.50
Nodes (3): 3. Suporte Nativo ao Threads (`threads.com` & `threads.net`) e Avaliação de `tribixbite/yt-dlp-threads`, Auditoria Técnica e Arquitetura `v3.0.0-rc.3`, Avaliação do `tribixbite/yt-dlp-threads`

### Community 98 - "[3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF"
Cohesion: 0.67
Nodes (3): [3.0.0-rc.10] — Tela de Status do WhatsApp e correção da leitura SAF, Alterado, Corrigido

## Knowledge Gaps
- **26 isolated node(s):** `REEL`, `POST`, `TV`, `STORIES`, `SHARE` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 494 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Corrigido` connect `Changelog — Devwolf Downloader` to `.load`, `localQueue.ts`, `LocalEngineManager`?**
  _High betweenness centrality (0.144) - this node is a cross-community bridge._
- **Are the 13 inferred relationships involving `GalleryDlLocalResolver` (e.g. with `Roteamento de Motores (`EngineRouter`)` and `.redditClassifiesFastly403WafAsRecoverableExtractionFailedAndRealPrivateAsTerminal()`) actually correct?**
  _`GalleryDlLocalResolver` has 13 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REEL`, `POST`, `TV` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `InstagramParsers` be split into smaller, more focused modules?**
  _Cohesion score 0.11193339500462535 - nodes in this community are weakly interconnected._
- **Why does `cleanNullableString()` connect `localQueue.ts` to `Changelog — Devwolf Downloader`, `HistoryView.tsx`?**
  _High betweenness centrality (0.141) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `DevwolfDownloadService` (e.g. with `Adicionado` and `Corrigido`) actually correct?**
  _`DevwolfDownloadService` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `frontend/package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.058693244739756366 - nodes in this community are weakly interconnected._