<div align="center">
  <img src="docs/assets/syrex-banner.png" alt="Ilustração do Syrex: aplicação móvel, cartões de dados e sinal de rede" width="100%" />
</div>

<h1 align="center">Syrex Android</h1>

<p align="center">
  Aplicação Android para automatização e acompanhamento de operações USSD, gestão de pedidos e integração com o serviço Syrex.
</p>

<p align="center">
  <a href="https://github.com/shelton-cpu/syrex-android/actions/workflows/syrex-apk-release.yml"><img alt="Workflow de APK" src="https://github.com/shelton-cpu/syrex-android/actions/workflows/syrex-apk-release.yml/badge.svg?branch=main"></a>
  <img alt="Android API 26+" src="https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Licença não definida" src="https://img.shields.io/badge/licen%C3%A7a-n%C3%A3o%20definida-lightgrey">
</p>

> **Imagem:** ilustração conceptual para a documentação; não é uma captura de ecrã da aplicação.

## Visão geral

O Syrex é uma aplicação Android nativa, escrita em Kotlin, que automatiza fluxos USSD através do serviço de acessibilidade do Android e integra-se com um serviço remoto para receber pedidos e comunicar resultados. A aplicação também inclui uma fila local, consulta de saldo, gestão de licença e emparelhamento, histórico, diagnóstico e suporte remoto.

A execução de operações USSD depende do dispositivo, do cartão SIM, da operadora, das permissões concedidas e dos perfis configurados. A imagem desta página é ilustrativa e não representa uma garantia de compatibilidade com uma operadora ou aparelho específico.

## Funcionalidades

- Recepção de pedidos por WebSocket e/ou polling HTTP.
- Fila local persistente, controlo de duplicados e recuperação de operações interrompidas.
- Execução de fluxos USSD configuráveis usando o serviço de acessibilidade.
- Gestão de pedidos, estados, tentativas, histórico e diagnóstico.
- Consulta e registo de saldos, incluindo processamento de SMS relacionados com saldo.
- Gestão de licença, emparelhamento de dispositivos e heartbeat.
- Suporte remoto com captura de ecrã sujeita ao consentimento do utilizador.

## Requisitos

- Android Studio recente ou linha de comandos com **JDK 17**.
- Android SDK com **Platform 34** e ferramentas de build compatíveis com Android Gradle Plugin 8.2.2.
- Dispositivo Android **API 26 ou superior**, com telefonia/SIM para operações USSD.
- Acessibilidade e permissões de telefone/SMS necessárias para os fluxos que forem usados.
- Um servidor Syrex compatível para receber pedidos e callbacks.

O Gradle Wrapper descarrega a distribuição Gradle 8.2.1 na primeira utilização.

## Compilar e testar

Na raiz do projecto:

```bash
# Testes unitários locais
./gradlew :app:testDebugUnitTest

# APK de depuração (assinada automaticamente com a chave debug)
./gradlew :app:assembleDebug

# APK release (requer configuração de assinatura)
./gradlew :app:assembleRelease
```

Saídas esperadas:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

Para executar os testes a partir do Android Studio, use a configuração Gradle `:app:testDebugUnitTest`. O repositório inclui testes unitários; a cobertura de integração com SIM, USSD, SMS, Accessibility Service e servidor depende de ambiente Android real e não é substituída pelos testes locais.

## Assinatura de release

Crie localmente `keystore.properties` (não versionar) com os dados do seu keystore:

```properties
storeFile=/caminho/seguro/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

O ficheiro e a chave estão excluídos pelo `.gitignore`. **Nunca** coloque keystores, passwords, tokens de produção ou ficheiros de propriedades com segredos no Git.

O workflow [`Gerar APK release`](.github/workflows/syrex-apk-release.yml) compila uma APK assinada e publica-a como artefacto do GitHub Actions por 30 dias. No CI são necessários os segredos do repositório:

- `SYREX_KEYSTORE_B64`: conteúdo do keystore codificado em Base64.
- `SYREX_SIGNING_PROPERTIES_B64`: conteúdo Base64 de três linhas `storePassword=...`, `keyAlias=...` e `keyPassword=...`.

O workflow é accionado por push para `main` e para a branch de trabalho configurada no YAML, ou manualmente numa das branches permitidas pelo job. A APK do workflow é um **artefacto de Actions**, não uma GitHub Release.

## Estrutura do repositório

```text
.
├── .github/workflows/       # CI e geração da APK
├── app/
│   ├── src/main/            # Aplicação Android (Kotlin, recursos e manifesto)
│   ├── src/test/            # Testes unitários
│   └── build.gradle.kts     # Configuração Android, versões e dependências
├── docs/
│   ├── ARCHITECTURE.md      # Mapa dos módulos e fluxos principais
│   └── assets/              # Imagens da documentação
├── gradle/                  # Gradle Wrapper
├── CONTRIBUTING.md
├── SECURITY.md
└── README.md
```

Os pacotes de implementação estão em `app/src/main/java/com/meganet/syrex/`: `api`, `data`, `license`, `model`, `products`, `realtime`, `remote`, `service`, `settings`, `sms`, `stats`, `ui`, `ussd`, `util` e `voice`.

## Segurança e privacidade

A aplicação usa permissões sensíveis de telefonia, SMS e acessibilidade. Conceda-as apenas num dispositivo e para operações que compreenda. O acesso remoto ao ecrã deve ser usado com consentimento explícito. A comunicação depende do URL de servidor configurado; use endpoints seguros (`https`/`wss`) em ambientes reais.

Consulte [SECURITY.md](SECURITY.md) para práticas de reporte e protecção de credenciais. A política de privacidade e os termos de distribuição devem ser definidos pelo responsável pelo serviço antes de uma publicação pública.

## Contribuir

Leia [CONTRIBUTING.md](CONTRIBUTING.md) antes de propor alterações. Alterações no fluxo de pedidos, USSD, licença, permissões ou assinatura devem incluir validação e uma descrição do impacto operacional.

## Licença

Ainda não existe um ficheiro de licença neste repositório. Os direitos de utilização, modificação e redistribuição não devem ser presumidos; o responsável pelo projecto deve escolher e adicionar uma licença antes de distribuição externa.
