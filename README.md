<div align="center">
  <img src="frontend/public/icons/icon-192.png" width="128" height="128" alt="Ícone do Devwolf Downloader" />
  <h1>Devwolf Downloader</h1>
  <p><strong>Do link à galeria, direto no Android.</strong></p>
  <p>Aplicativo da <a href="https://devwolf.com.br">DevWolf</a> para salvar vídeos, fotos e áudios no dispositivo.</p>
  <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" />
  <img alt="Capacitor" src="https://img.shields.io/badge/Capacitor-119EFF?style=flat-square&logo=capacitor&logoColor=white" />
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white" />
  <p><a href="https://github.com/rafadgarcia/devwolf-downloader/releases">Baixar APK</a> · <a href="#como-funciona">Como funciona</a> · <a href="#desenvolvimento">Desenvolvimento</a></p>
</div>

## Instalação

Baixe um APK assinado em [GitHub Releases](https://github.com/rafadgarcia/devwolf-downloader/releases). O app requer Android 7.0 ou superior.

| APK | Indicado para |
| --- | --- |
| **ARM64** (`arm64-v8a`) | A maioria dos celulares Android atuais |
| **ARM 32 bits** (`armeabi-v7a`) | Aparelhos ARM mais antigos |
| **x86_64** | Emuladores e dispositivos com essa arquitetura |
| **Universal** | Quando você não souber a arquitetura do aparelho |

Para atualizar pelo próprio app, abra **Ajustes → Atualizações**. Ative **Incluir versões de teste** para receber versões RC. O Android exige o mesmo certificado da instalação existente para atualizar por cima dela.

## O que o app faz

| Função | Como usar |
| --- | --- |
| Baixar por link | Cole a URL no app ou use **Compartilhar → Devwolf Downloader** no app de origem. Escolha o formato e a qualidade quando disponíveis. |
| Salvar carrosséis | Fotos e vídeos são tratados como itens individuais, na ordem do post. No histórico, é possível abrir ou compartilhar cada item ou compartilhar o conjunto. |
| Acompanhar downloads | A fila executa até dois downloads simultâneos. A tela inicial mostra o progresso e **Baixados** reúne as mídias e as ações de abrir, compartilhar e repetir. |
| Usar a bolha flutuante | Ative o atalho nos Ajustes e conceda a permissão de sobreposição. Toque na bolha para ler um link copiado e encaminhá-lo ao app. |
| Importar Status do WhatsApp | Abra **WhatsApp Status** pelo menu da tela inicial, autorize a pasta pelo seletor do Android e toque na mídia para salvar uma cópia. A tela trabalha com arquivos locais disponíveis na pasta selecionada. |
| Conectar contas | Em **Contas e Sessões**, conecte Instagram, Reddit ou Threads quando um conteúdo autorizado exigir sessão. Use **Logout** para revogar a sessão salva. |
| Atualizar o motor | Em **Configurações → yt-dlp**, é possível consultar a versão do yt-dlp, escolher o canal Stable ou Nightly, atualizar e voltar à versão anterior. |
| Consultar diagnóstico | Em **Ajustes → Diagnóstico e Performance**, consulte a causa da última falha e abra os detalhes técnicos para ver motor, estratégia e tempos. |

As mídias são salvas pelo MediaStore nas pastas `Movies/Devwolf Downloader`, `Pictures/Devwolf Downloader` e `Music/Devwolf Downloader`, conforme o tipo de arquivo.

## Como funciona

A interface React roda dentro do Capacitor. O plugin `DevwolfNative` recebe as ações do usuário e o serviço Android mantém a fila e coordena a execução. O `EngineRouter` escolhe o resolvedor por plataforma. Depois de obter a mídia, o serviço baixa os arquivos, usa FFmpeg quando o formato exigir processamento e publica o resultado na galeria.

| Plataforma | Resolução de mídia |
| --- | --- |
| Instagram e Threads | Devwolf Native Resolver (DNR), escrito em Kotlin, com fallback para yt-dlp em falhas recuperáveis |
| Pinterest e Reddit | Resolvedor Kotlin, com fallback para yt-dlp quando necessário |
| YouTube e Shorts | yt-dlp para vídeo e áudio, com resolvedor Kotlin para imagens de posts da comunidade e miniaturas |
| TikTok e Facebook | yt-dlp |
| X / Twitter | yt-dlp, com resolvedor local para publicações só com imagens |

O suporte depende do tipo de mídia e da disponibilidade na plataforma. Conteúdo restrito exige autorização e uma sessão válida quando aplicável. O processamento e a fila ficam no aparelho. Os downloads e as verificações de atualização usam a rede.

## Stack

| Camada | Tecnologia e responsabilidade |
| --- | --- |
| Interface | **React 18**, **TypeScript**, **Vite** e **Tailwind CSS** para telas, navegação e feedback de download |
| Integração Android | **Capacitor 8** e **Kotlin** para ligar a interface ao serviço de download, à área de transferência e ao compartilhamento do Android |
| Resolução e processamento | **DNR**, resolvedores Kotlin, **yt-dlp** e **FFmpeg** |
| Armazenamento | **MediaStore** para a galeria, seletor de documentos do Android para Status e **Android Keystore** para proteger sessões persistentes |
| Testes e distribuição | **Vitest**, testes unitários do **Gradle**, **R8** e **GitHub Actions** para build e publicação dos APKs assinados |

### Segurança e privacidade

O app não depende de um servidor da DevWolf para processar downloads. O cliente HTTP dos resolvedores nativos valida destinos HTTPS e redirecionamentos. O yt-dlp tem sua própria pilha de rede. O diagnóstico remove dados sensíveis antes da exportação. O atualizador valida pacote e certificado antes de encaminhar o APK ao instalador e confere o SHA-256 quando o GitHub fornece o hash.

## Desenvolvimento

Pré-requisitos: **Node.js 24**, **JDK 21** e **Android SDK 36**. Execute a partir da raiz do repositório.

```bash
cd frontend
npm ci
npm test
npm run build
npx cap sync android
cd ../android
./gradlew testDebugUnitTest assembleDebug
```

No Windows, use `.gradlew.bat testDebugUnitTest assembleDebug` na pasta Android. Os APKs de desenvolvimento ficam em `android/app/build/outputs/apk/debug/`. Para assinatura e publicação, consulte o guia de manutenção.

## Documentação

- [Arquitetura do DNR](docs/DNR-ARCHITECTURE.md) — estratégias, roteamento e diagnóstico.
- [Atalhos Android](docs/ANDROID-QUICK-ACTIONS.md) — compartilhamento e bolha flutuante.
- [Manutenção e releases](docs/maintenance.md) — builds, assinatura e validação no aparelho.
- [Solução de problemas](docs/troubleshooting.md) — falhas de download, permissões e galeria.
- [Decisões de arquitetura](DECISIONS.md) e [changelog](CHANGELOG.md) — histórico técnico e mudanças por versão.

A arquitetura anterior com VPS está preservada na [tag v2.0.0](https://github.com/rafadgarcia/devwolf-downloader/tree/v2.0.0).
