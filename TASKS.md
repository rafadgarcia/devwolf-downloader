# TASKS.md — Devwolf Downloader

Checklist de acompanhamento do projeto.

## Etapa 1 — Fundação, Git e Contratos
- [x] Inicializar repositório Git e configurar `.gitignore`
- [x] Criar `AGENTS.md` com regras, propriedade e contratos de API/motores
- [x] Criar `DECISIONS.md` com decisões arquiteturais
- [x] Criar `config/routes.yaml` com allowlist de domínios, tracking params e fallback ordenado
- [x] Verificar ambiente local e disponibilidade do `graphify`

## Etapa 2 — Backend, Banco de Dados e Motores
- [x] Schema SQLite WAL e migrações versionadas (`users`, `sessions`, `settings`, `jobs`, `job_attempts`, `files`, `engine_status`, `maintenance_events`)
- [x] Autenticação Argon2id, cookies seguros, CSRF e rate limiting
- [x] Validador rigoroso de URL, normalização e proteção SSRF (DNS + redirects)
- [x] Adaptadores uniformes: `yt-dlp`, `gallery-dl` (com ZIP para carrossel) e `cobalt` (tunnel/redirect/picker/error)
- [x] Worker separado com lease atômico, circuit breaker, fallback ordenado e limpeza periódica
- [x] Endpoints REST + SSE + `/share-target` + `/healthz` / `/readyz`
- [x] Testes automatizados (`pytest`) cobrindo segurança, fila, fallback, cancelamento e fluxo real

## Etapa 3 — Frontend, PWA e Experiência Mobile
- [x] Estrutura React + TypeScript + Vite + Tailwind (`pt-BR`, dark mode `#101012` / `#1C1C20` / `#A3E635`)
- [x] Tela de login e preservação de compartilhamento pós-login
- [x] Clipboard inteligente (mount/focus/visibilitychange com debounce 500ms, mutex e extração local)
- [x] Fluxo manual, detecção instantânea de plataforma, deduplicação de 10 minutos e seletor de múltiplas URLs
- [x] Progresso real via SSE + fallback polling, barra honesta (indeterminada quando sem tamanho) e entrega de arquivo
- [x] Abas Histórico, Motores (saúde + avisos reais) e Ajustes
- [x] Manifest PWA (`share_target` POST), ícones e Service Worker seguro (sem cache de API/mídia)
- [x] Build de produção e testes unitários (`vitest`)

## Etapa 4 — Docker, Scripts de Operação e Documentação
- [x] Criar `.env.example` e `compose.yml` (backend, worker não-root, builder PWA, volume SQLite/mídia, integração com Cobalt externo)
- [x] Implementar `ops/update-cobalt.sh`, `ops/cobalt-update.service` e `ops/cobalt-update.timer` com `flock`, digest check e rollback automático
- [x] Implementar `ops/check-engine-updates.sh`, `ops/update-worker.sh` e `ops/backup.sh`
- [x] Redigir `README.md` e `docs/{deployment,maintenance,troubleshooting}.md` em pt-BR com inventário read-only e limitações reais

## Etapa 5 — Graphify e Verificação Integrada
- [x] Gerar grafo AST/estrutural em `graphify-out/` (`graph.json` e `GRAPH_REPORT.md`)
- [x] Validar `docker compose config`, sintaxe dos scripts bash (`bash -n`) e estrutura integrada

## Etapa 6 — Fase 2: Devwolf Downloader Híbrido (Android + VPS)
- [x] Criar repositório privado `rafadgarcia/devwolf-downloader` e publicar baseline `v1.0.0`
- [x] Configurar ambiente Android SDK/JDK/Capacitor e publicar contrato `DevwolfNative`
- [x] Implementar camada nativa Kotlin (`android/`): `yt-dlp` + `FFmpeg`, Modo Status, MediaStore, `ACTION_SEND`, Foreground Service, notificações, updater/rollback e cofre `EncryptedSharedPreferences`
- [x] Atualizar backend (`CORS`/`Bearer`, Modo Status FFmpeg, rotas Facebook `/share/r/`) e frontend (UI híbrida, Modo Status, histórico unificado)
- [x] Build do APK (`assembleDebug`), testes unitários (`pytest`, `vitest`, `testDebugUnitTest`), CI/CD GitHub Actions e Release `v2.0.0` com APK anexado

## Etapa 7 — Fase 3: Devwolf Downloader v3.0.0 (100% Local Android + DNR Instagram)
- [x] Preservar arquitetura híbrida na branch `archive/vps-hybrid` e tag `v2.0.0`, atualizar `.gitignore` (excluindo `docs/Rposty.apk` e `docs/rev-eng/sources/`) e limpar infraestrutura VPS da `main`
- [x] Implementar `Devwolf Native Resolver (DNR)` para Instagram (`EmbedCaptionedStrategy`, `WebPageJsonStrategy`, `AuthorizedWebApiStrategy`), `SafeHttpClient` anti-SSRF, `HttpMediaDownloader` e `GalleryDlLocalResolver` (Pinterest, Reddit, Twitter/X imagens)
- [x] Implementar contrato estruturado de 11 erros (`DevwolfErrorCode`), `EngineRouter` central e login opcional via `InstagramSessionActivity` (WebView oficial + `SecureVault`)
- [x] Eliminar `getInfo()` duplicado no `DevwolfDownloadService` (passo único `--no-simulate --no-warnings --print before_dl:...`) e tornar `YoutubeDL`/`FFmpeg` lazy-loaded
- [x] Corrigir `LocalEngineManager` para ler versão real do binário `yt-dlp`, suportar auto-check inicial/24h, canais `Stable`/`Nightly`, validação pós-update e rollback
- [x] Publicar itens de carrossel individualmente no `MediaStore` (rejeitando `.zip`) e exibir progresso/ações por item na UI
- [x] Remover login/fallback/configurações de VPS do frontend, adicionar `PerformanceTracker` + área de Diagnóstico/Performance sanitizada e otimizar APK com R8 + ABI splits mantendo assinatura compatível com `v2.0.0`

## Etapa 8 — v3.0.0-rc.2: Correções Instagram (DNR/CAPTCHA) & Reddit (403/Share Links)
- [x] Eliminar falsos positivos de `CAPTCHA_REQUIRED` em `InstagramParsers.classifyFailure` ignorando `<script>`/`<style>`/`<noscript>`/`<meta>`/`<link>` da shell Polaris e restringindo detecção a redirects `/challenge/` / `/checkpoint/`, JSON estruturado e DOM visível
- [x] Extrair `media_id` de `<meta property="al:ios:url">` e `al:android:url` em `InstagramParsers.extractPageContext` e priorizar execução *session-first* (`WebPageJsonStrategy` -> `AuthorizedWebApiStrategy` -> `EmbedCaptionedStrategy`) no `InstagramNativeResolver`
- [x] Alinhar `--user-agent` do fallback `yt-dlp` em `DevwolfDownloadService` com o `User-Agent` salvo da sessão WebView do Instagram e registrar `strategyAttempts` e `httpStatus` no `PerformanceTracker`
- [x] Diferenciar bloqueio WAF/Fastly HTTP 403 (`EXTRACTION_FAILED` recuperável + fallback `old.reddit.com` + `yt-dlp`) de conteúdo realmente privado (`PRIVATE_MEDIA`) no `GalleryDlLocalResolver` e `ErrorClassifier`, além de resolver links `/r/<sub>/s/<id>` sem anexar `.json` em paths não resolvidos
- [x] Bump para `v3.0.0-rc.2` (`versionCode 30002`), suítes de testes (`vitest` + `testDebugUnitTest`), build de APKs assinados, atualização do `graphify-out/` e prerelease no GitHub

## Etapa 9 — v3.0.0-rc.3: Pinterest Vídeo, TikTok, Threads, Contas Multiplataforma & Diagnóstico
- [x] Corrigir detecção de Pins de vídeo no Pinterest (`GalleryDlLocalResolver.kt` + validação MIME/magic bytes em `HttpMediaDownloader.kt`) delegando HLS/vídeo ao `yt-dlp` sem retornar thumbnail como sucesso
- [x] Corrigir falso positivo de `EXTRACTOR_OUTDATED` no TikTok (`ResolverContract.kt`), leitura/persistência real do binário zipapp `yt-dlp` (`LocalEngineManager.kt`), preservação do `--user-agent` nativo no `yt-dlp` e captura de `exitCode` / `httpStatus` / `rawErrorSanitized` (`DevwolfDownloadService.kt`)
- [x] Implementar suporte completo ao **Threads** (`threads.net` / `threads.com`): `UrlExtractor.kt`, `ThreadsNativeResolver.kt`, `EngineRouter.kt`, frontend (`url.ts`, `HistoryView.tsx`, `EnginesView.tsx`) e cookies `.threads.net`/`.threads.com`
- [x] Implementar gerenciador **Contas e Sessões** multiplataforma (`Instagram`, `Reddit` OAuth2 PKCE + WebView, `Threads`) em `SecureVault.kt`, `InstagramSessionActivity.kt`, `DevwolfNativePlugin.kt` e `SettingsView.tsx` com logout isolado por domínio e `AUTH_REQUIRED` contextualizado (`errorContract.ts`, `JobCard.tsx`)
- [x] Expandir `PerformanceTracker.kt` e **Diagnóstico e Performance** em `SettingsView.tsx` com todos os 9 campos sanitizados
- [x] Bump para `v3.0.0-rc.3` (`versionCode 30003`), suítes de testes, build de APKs assinados, `graphify update .` e prerelease no GitHub

## Etapa 10 — v3.0.0-rc.4: Redesign Rposty, Tema Roxo Glassmorphism & Thumbnails Nativas
- [x] Gerador nativo de thumbnails JPEG base64 (`480px`, `quality=75`) para vídeos e fotos em `MediaStoreHelper.kt`, anexado em `DevwolfDownloadService.kt` e persistido para os 24 itens recentes em `LocalQueueStore.kt`
- [x] Redesign Rposty + sistema de design roxo/índigo (`#0D0B1E`, `#7C5CFF`, cards glassmórficos): Hero card no topo, grade **Baixado recentemente**, FAB `+` + modal **Adicionar link**, menu `⋮` no cabeçalho (sem barra inferior) e movimentação de **Modo Status** e **Tema** exclusivamente para **Ajustes**
- [x] Remoção de rótulos redundantes `"Local"` na UI e nos rótulos de fase nativos em pt-BR (`DevwolfDownloadService.kt`)
- [x] Tema nativo `#0D0B1E` em `colors.xml`, `styles.xml` (`AppTheme.NoActionBarLaunch`) e `MainActivity.kt` (status bar, navigation bar e WebView sem flash branco)
- [x] Bump para `v3.0.0-rc.4` (`versionCode 30004`), `npx cap sync android`, suítes de testes (`vitest` + `testDebugUnitTest`), build de APKs assinados, `graphify update .` e prerelease no GitHub

## Etapa 11 — v3.0.0-rc.5: Estabilização R8/yt-dlp, FFmpeg, Botão Voltar, Polimento UI & Navegador OAuth
- [x] Regras ProGuard/R8 para Jackson (`com.fasterxml.jackson.**`), Apache Commons (`org.apache.commons.**`), XZ (`org.tukaani.xz.**`), Kotlin Metadata e Chromium em `proguard-rules.pro`
- [x] Correção de leitura de zipapp com shebang via `ZipInputStream`, `updateLock` e atraso de 15s no auto-update (`LocalEngineManager.kt`, `DevwolfNativePlugin.kt`)
- [x] Correção do motor inicial por plataforma, inicialização conjunta `YoutubeDL` + `FFmpeg` em `executeSinglePassYtdlp`, sanitização de `JSONObject.NULL` (`optCleanString`) e atualização imediata de progresso (`DevwolfDownloadService.kt`, `InstagramParsers.kt`, `ThreadsNativeResolver.kt`)
- [x] Interceptação do botão Voltar do Android (`MainActivity.kt` + `App.tsx`) para fechar modais ou retornar à aba **Início** antes de sair do app
- [x] Botão **Navegador** + deep link `devwolf://oauth-callback` para Reddit OAuth2 PKCE no navegador do dispositivo e sessão persistente em `InstagramSessionActivity.kt` / `AndroidManifest.xml`
- [x] Polimento de UI (`Header.tsx`, `AddLinkModal.tsx`, `HistoryView.tsx`, `EnginesView.tsx`, `SettingsView.tsx`, `localQueue.ts`, `hybridOrchestrator.ts`) e bump para `v3.0.0-rc.5` (`versionCode 30005`)

## Etapa 12 — v3.0.0-rc.6: Deduplicação com Galeria, Limpeza de Histórico, Login Direto SPA & Ícones SVG
- [x] Implementar `MediaStoreHelper.doesMediaExist` e `DevwolfNativePlugin.checkMediaExists` integrados ao bloqueio de duplicatas no frontend (`localQueue.ts`, `nativeBridge.ts`, `App.tsx`)
- [x] Implementar `LocalQueueStore.clearHistory` e `DevwolfNativePlugin.clearLocalDownloadHistory` com botão **Limpar histórico** em `HistoryView.tsx` (preservando mídias da Galeria e jobs ativos)
- [x] Remover botão **Navegador** de `InstagramSessionActivity.kt`, aplicar tema Purple Glass, adicionar captura SPA (`doUpdateVisitedHistory` + poll `1200ms`) + `isAuthenticatedRedditCookie` (`reddit_session` / `token_v2` `t2_...`) e alinhar `resolveYtdlpUserAgent` para `reddit` em `DevwolfDownloadService.kt`
- [x] Substituir abreviações de plataforma por ícones SVG (`PlatformIcon.tsx`) e simplificar `SettingsView.tsx` removendo caixa técnica OAuth2/`localhost` e rodapé redundante
- [x] Bump para `v3.0.0-rc.6` (`versionCode 30006`), `npx cap sync android`, suítes de testes (`vitest` + `testDebugUnitTest`), build de APKs assinados, `graphify update .` e prerelease no GitHub

## Etapa 13 — Revisão de Consistência, Performance & Segurança (pós rc.6, não lançado)
- [x] `ErrorClassifier.fromYtdlpOutput`: códigos HTTP só com contexto explícito (sem falsos `RATE_LIMITED`/`MEDIA_UNAVAILABLE` por IDs numéricos), FFmpeg ausente como falha local e padrões de rede mais precisos
- [x] `LocalQueueStore` com cache em memória compartilhado e persistência só em mudança de status ou a cada 1,5 s; throttle de 250 ms nos eventos de progresso do `yt-dlp`; throttle de gravação no `localStorage`
- [x] Limite de 2 downloads simultâneos com estado `queued`, cancelamento sem sobrescrever jobs finalizados e jobs em execução preservados ao recriar a Activity
- [x] Progresso agregado entre streams (`bestvideo+bestaudio`) e mensagem explícita para o limite de 500 MB
- [x] Segurança: HTTPS-only (`network_security_config`), `InstagramSessionActivity` não exportada, assinatura de release com opt-in explícito de chave debug, faixas SSRF corrigidas (TEST-NETs, NAT64, 6to4, Teredo) e sanitização de cookies/tokens unificada
- [x] Alinhar tabela de rotas/mensagens do frontend com o Kotlin, atualizar `AGENTS.md`, reescrever `docs/maintenance.md` / `docs/troubleshooting.md` e remover legado VPS (`docs/deployment.md`, `frontend/Dockerfile`) e testes de exemplo do Capacitor
- [x] Rodar `testDebugUnitTest` + build de APKs no CI
- [ ] Validar em aparelho real (cancelamento e fila)

## Etapa 14 — Atualização do app pelo GitHub Releases (não lançado)
- [x] `AppUpdateManager.kt`: consulta de releases públicos (SemVer + opção de pre-release), escolha do APK por ABI, download com progresso/cancelamento, verificação SHA-256/pacote/assinatura e APK guardado para reinstalar sem novo download
- [x] Métodos `getAppUpdateState`/`checkAppUpdate`/`downloadAppUpdate`/`cancelAppUpdateDownload`/`deleteDownloadedAppUpdate`/`installAppUpdate` + evento `appUpdateProgress`; permissão `REQUEST_INSTALL_PACKAGES`
- [x] Seção **Ajustes → Atualizações** (`AppUpdatesSection.tsx`) com retomada da instalação após conceder "Instalar apps desconhecidos"
- [x] Tornar o repositório público e publicar um release com assets no padrão `devwolf-downloader-<tag>-<abi>-release.apk`
- [ ] Validar em aparelho real (permissão, instalador, APK mantido após cancelar a instalação)

## Etapa 16 — v3.0.0-rc.14

- [x] Simplificar Contas e Sessões, remover Modo Status da interface e limpar APKs obsoletos.
- [x] Fazer avisos de status desaparecerem automaticamente após quatro segundos.
- [x] Atualizar versão para 3.0.0-rc.14 (versionCode 30014), testar frontend e Android, e sincronizar Capacitor.
- [x] Publicar pré-release e APKs assinados pelo GitHub Actions.

## Etapa 19 — Ajustes funcionais, limpeza e polimento (não lançado)

- [x] Fazer **Economia de dados**, **Aviso de download concluído** e **Atualização automática do yt-dlp** valerem no Android (`NativePreferences`, `setNativePreferences`).
- [x] Apagar pastas temporárias de downloads interrompidos ao abrir o app e em **Limpar cache** (`JobWorkspaces`).
- [x] Remover o pipeline do Modo Status do serviço e do `StatusModeProcessor`, e a limpeza `remote_` da época da VPS.
- [x] User-Agent da API do Reddit derivado de `BuildConfig.VERSION_NAME`.
- [x] Títulos amigáveis nos cards, porcentagem no histórico, **Abrir** como ação principal, filtros sem barra de rolagem e título duplicado em Ajustes.
- [x] `@capacitor/cli` em `devDependencies`; `npm audit --omit=dev` sem vulnerabilidades.
- [ ] Validar em aparelho real: as três opções dos Ajustes, a limpeza de pastas órfãs e o cofre, o SAF e a barra do sistema nos dois temas.
