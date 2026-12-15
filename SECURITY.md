# Segurança

O Syrex interage com telefonia, SMS, acessibilidade, serviços em foreground e um servidor remoto. Uma falha pode expor credenciais ou afectar operações de uma linha móvel.

## Reportar uma vulnerabilidade

Não publique tokens, dados de clientes, números telefónicos ou detalhes exploráveis num issue público. Contacte privadamente o mantenedor do repositório e inclua uma descrição reproduzível, impacto, versões afectadas e uma mitigação sugerida. Não envie credenciais activas; revogue-as e reporte apenas a ocorrência.

## Regras para desenvolvimento e operação

- Não guardar segredos, dados reais de clientes, SMS, keystores ou APKs assinadas no Git.
- Guardar `SYREX_KEYSTORE_B64` e `SYREX_SIGNING_PROPERTIES_B64` como segredos do GitHub Actions; limitar quem pode alterar workflows e aceder a artefactos.
- Usar `https`/`wss` para servidores reais. HTTP e WebSocket sem TLS não protegem credenciais nem payloads em trânsito.
- Não colocar tokens em URLs nem em logs. O protocolo actual de suporte remoto ainda transporta o token na query string por compatibilidade; até o servidor suportar autenticação por cabeçalho/mensagem, usar exclusivamente `wss` e configurar o servidor/proxies para não guardar queries. O cliente não deve registar essa URL.
- Redactar cabeçalhos e corpos de autenticação nas ferramentas de diagnóstico.
- Tratar dados recebidos do servidor como entrada não confiável e validar acções, identificadores e estados antes de executar operações.
- Solicitar apenas permissões necessárias e explicar ao operador por que são usadas.
- Alterações à chave de assinatura podem impedir actualizações de instalações existentes; preservar a chave com armazenamento seguro e controlo de acesso.

## Âmbito

Este ficheiro descreve práticas recomendadas; não constitui uma auditoria de segurança nem uma garantia de que todos os riscos no código actual estejam mitigados. O responsável pela distribuição deve manter política de privacidade, resposta a incidentes e configuração do servidor alinhadas com a aplicação.
