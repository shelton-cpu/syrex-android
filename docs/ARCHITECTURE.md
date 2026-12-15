# Arquitectura

Este documento resume a organização actualmente observável no código. Não é uma especificação do protocolo do servidor nem substitui os contratos de API.

## Mapa de componentes

```mermaid
flowchart LR
    UI[Activities e views\nMainActivity / Settings / Pairing] --> DATA[Stores locais\nSharedPreferences e modelos]
    UI --> ENGINE[ExecutorService]
    ENGINE --> QUEUE[Fila local e estados de pedidos]
    ENGINE --> USSD[TransferEngine]
    USSD --> ACCESS[SyrexAccessibilityService]
    ACCESS --> TEL[Android / SIM / menus USSD]
    ENGINE --> API[Retrofit / SyrexApi]
    REALTIME[SyrexWebSocket] --> ENGINE
    API --> SERVER[Servidor Syrex]
    REALTIME --> SERVER
    SMS[SMS receivers] --> BALANCE[Stores de saldo e contadores]
    REMOTE[RemoteSupportService / Client] --> SERVER
```

## Responsabilidades por pacote

| Pacote | Responsabilidade principal |
| --- | --- |
| `api` | Retrofit, cliente HTTP e contrato de endpoints. |
| `data` | Fila, pedidos, perfis USSD, saldos, contadores, histórico, retry e planeamento de divisão. |
| `license` | Validação e estado local da licença. |
| `model`, `products` | Modelos de domínio, catálogo e persistência de produtos. |
| `realtime` | Canal WebSocket para eventos e pedidos remotos. |
| `remote` | Estado de consentimento e cliente de suporte remoto. |
| `service` | Executor em foreground, serviço de suporte e receivers Android. |
| `settings` | Preferências e configuração local. |
| `sms`, `stats` | Recepção de SMS e estatísticas. |
| `ui` | Activities, adapters e views da interface. |
| `ussd` | Reconhecimento de menus, etapas e execução de transferências USSD. |
| `util`, `voice` | Rede, logs, permissões, auditoria, formatação, estado e síntese de voz. |

## Fluxo de pedido

1. O pedido chega pelo canal remoto (polling ou WebSocket) ou é colocado na fila local.
2. O executor valida condições operacionais e persiste as transições de estado.
3. O motor USSD interage com o fluxo da operadora através do Android e do serviço de acessibilidade.
4. O resultado é guardado localmente e enviado ao servidor por callback; falhas de rede podem manter callbacks pendentes para nova tentativa.
5. Em reinício, o armazenamento local permite recuperar pedidos. Estados cujo resultado possa ser ambíguo devem ser tratados com cautela para evitar repetição de uma operação já executada.

## Pontos de integração Android

- `AndroidManifest.xml`: permissões, Activities, serviços, receivers e tipos de foreground service.
- `res/xml/syrex_accessibility_config.xml`: configuração do Accessibility Service.
- `service/ExecutorService.kt`: ciclo de vida do motor e processamento de pedidos.
- `ussd/TransferEngine.kt` e `ussd/SyrexAccessibilityService.kt`: execução e observação dos ecrãs USSD.
- `api/SyrexApi.kt` e `realtime/SyrexWebSocket.kt`: integração de rede.

## Persistência e limites

Os stores usam `SharedPreferences` e JSON em várias áreas. É uma abordagem directa para volumes limitados, mas alterações concorrentes, dados grandes e migrações exigem cuidado. Para refactor futuro, considerar separar regras de domínio de Android/UI e avaliar uma base de dados transaccional para dados operacionais que necessitem consistência mais forte.

## Validação

- Testes JVM: `./gradlew :app:testDebugUnitTest`.
- Build debug: `./gradlew :app:assembleDebug`.
- Operações reais USSD, recepção SMS, acessibilidade, foreground service e consentimento de captura precisam de validação em dispositivo físico e com configuração de servidor de teste.
