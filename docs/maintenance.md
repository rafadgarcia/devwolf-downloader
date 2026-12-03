# Guia de Manutenção — Devwolf Downloader (Android `v3.x`)

> O guia de manutenção da arquitetura híbrida (VPS, Cobalt, Docker, backup SQLite) está preservado na branch `archive/vps-hybrid` e na tag `v2.0.0`.

---

## 1. Atualização do motor `yt-dlp`

- O `LocalEngineManager` verifica atualizações automaticamente ~15 s após abrir o app e depois a cada 24 h (canal `Stable` por padrão; `Nightly` é opt-in em **Configurações → yt-dlp**).
- A atualização só é aplicada quando **não há downloads ativos ou na fila**. Após atualizar, o binário é validado (`YoutubeDL.version`); se a validação falhar, o rollback para a versão anterior é automático.
- Atualização (**Verificar / Atualizar agora**) e rollback manuais ficam em **Configurações → yt-dlp**.

## 2. Fila, histórico e arquivos temporários

- A fila nativa (`files/devwolf_local_queue.json`) é a fonte de verdade: mantém até 100 jobs (miniaturas apenas nos 24 mais recentes). Ela fica em memória e só é gravada em disco quando um job muda de status ou, para progresso puro, no máximo a cada 1,5 s.
- O frontend mantém uma cópia em `localStorage` apenas como cache de exibição; na inicialização ela é reconciliada com a fila nativa (`getLocalDownloadQueue`).
- No máximo **2 downloads** rodam ao mesmo tempo (`DevwolfDownloadService.MAX_CONCURRENT_DOWNLOADS`); os demais aparecem como **Na fila…**.
- Arquivos temporários ficam em `cacheDir/jobs/<jobId>` e são removidos ao final de cada job. **Ajustes → Limpar cache** remove resíduos e APKs antigos em `filesDir/updates`; um APK de atualização atual que ainda aguarda instalação é preservado. O app também limpa automaticamente o APK assim que a versão fica instalada ou obsoleta.
- **Baixados → Limpar histórico** remove jobs concluídos/falhos/cancelados sem apagar mídias da Galeria.

## 3. Build e assinatura de release

```bash
cd frontend && npm ci && npm test && npm run build && npx cap sync android
cd ../android && ./gradlew testDebugUnitTest assembleRelease
```

- Com keystore própria: defina `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` e `RELEASE_KEY_PASSWORD`.
- Sem keystore, o build de release **falha de propósito**. Para assinar com a chave de debug local (por exemplo, para manter compatibilidade de atualização com APKs antigos assinados com ela), habilite explicitamente:
  - `DEVWOLF_ALLOW_DEBUG_SIGNING=true ./gradlew assembleRelease`, ou
  - `./gradlew assembleRelease -PallowDebugSigning=true`.
- O CI usa os secrets de assinatura quando disponíveis. Em PRs de forks, que não recebem secrets do repositório, usa a chave de debug efêmera apenas para validação; esses APKs não podem atualizar instalações de release.
- Para builds assinadas no GitHub Actions, os secrets de repositório são `ANDROID_RELEASE_KEYSTORE_BASE64`, `ANDROID_RELEASE_STORE_PASSWORD`, `ANDROID_RELEASE_KEY_ALIAS` e `ANDROID_RELEASE_KEY_PASSWORD`. O workflow decodifica a keystore somente em `$RUNNER_TEMP`; tags de release falham se algum secret estiver ausente. Não versione a keystore, um `.env` com senhas ou valores de secrets.

## 4. Versionamento

A versão base fica em `android/app/build.gradle` (`versionName`, hoje `3.0.0-rc.15`). O CI sobrescreve a versão de cada build (`DEVWOLF_VERSION_NAME`/`DEVWOLF_VERSION_CODE`):

| Evento | `versionName` | Publicação |
| --- | --- | --- |
| Push na `main` | `<base>.<execução>` (ex.: `3.0.0-rc.15.231`); base sem `-` vira `<base>-dev.<execução>` | Pre-release automático, chave oficial |
| Tag `v*` | igual à tag (ex.: `3.0.0-rc.16`) | Release com as notas do `CHANGELOG.md` |
| Pull request | `<base>` | Nenhuma (chave de teste) |

O `versionCode` é sempre `31000000 + número da execução`, então todo build publicado instala por cima do anterior. Builds locais usam os valores de fallback do `build.gradle` (`30015`) e, por isso, não atualizam um app instalado a partir do GitHub.

Para um release nomeado, atualize juntos a base em `android/app/build.gradle`, `version` em `frontend/package.json`, `CHANGELOG.md` e `TASKS.md`, e crie a tag. Depois de um release estável (base sem `-`), suba a base para a próxima versão de teste (ex.: `3.0.1-rc.1`) para que os builds automáticos continuem sendo oferecidos como atualização.

## 5. Publicação de releases para a atualização no app

A seção **Ajustes → Atualizações** lê os releases públicos do GitHub. Cada push na `main` publica um pre-release automático (`build automático`), visível com **Incluir versões de teste** ligado. O CI mantém só os 10 builds automáticos mais recentes; releases nomeados (tags `v*`) nunca são apagados. Para um release ser oferecido:

- A tag segue SemVer (`v3.0.0`, `v3.0.0-rc.11`). Pre-releases só aparecem com **Incluir versões de teste** ligado.
- Os APKs são anexados como `devwolf-downloader-<tag>-<abi>-release.apk` (ex.: `-arm64-v8a-`, `-armeabi-v7a-`, `-x86_64-`) e `devwolf-downloader-<tag>-universal-release.apk`.
- Todos os APKs são assinados com a **mesma chave** do app já instalado; caso contrário o app recusa a instalação.

Com a versão sincronizada e o changelog revisado, crie uma tag anotada no commit que será distribuído. Envie a tag para o GitHub.

```bash
git tag -a v3.0.0-rc.N -m "Devwolf Downloader v3.0.0-rc.N"
git push origin v3.0.0-rc.N
```

Substitua `N` pelo número da próxima versão. Acompanhe o workflow **Devwolf Downloader CI**. O job `publish-release` compara a tag com a anterior e verifica pacote, versão e certificado dos APKs. Após as verificações, publica os quatro APKs em **Releases**. Um push comum na `main` gera artefatos de CI. A atualização dentro do app fica disponível depois da publicação em **Releases**.

## Validação em aparelho antes da próxima release

- Atualize por cima da rc.13 e confirme que o Android aceita a assinatura e preserva as sessões e o histórico.
- Envie um link ao app fechado pelo compartilhamento do Android. Durante o download, abra Ajustes, limpe o cache, volte ao download e confirme que a mídia chega à Galeria.
- Tente baixar a mesma mídia e confira se só há um aviso com **Abrir**, que some depois de quatro segundos. Apague a mídia pela Galeria, volte ao histórico e confira a mensagem ao tentar abrir.
- Abra a tela de contas com fonte ampliada e TalkBack, conferindo o foco nos botões **Conectar** e **Logout**.

O workflow de tags confere a versão, a assinatura e se o commit inclui a tag anterior antes de publicar os APKs.
