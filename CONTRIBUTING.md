# Contribuir

Obrigado por ajudar a melhorar o Syrex. As operações USSD podem ter efeitos reais na conta/SIM; priorize segurança, idempotência e diagnóstico claro.

## Antes de começar

- Confirme que está na branch de trabalho correcta.
- Não inclua credenciais, tokens, keystores, dumps de SMS, dados pessoais ou logs reais.
- Para alterações de comportamento, descreva o cenário operacional e o resultado esperado.

## Processo recomendado

1. Faça uma alteração pequena e focada.
2. Acrescente ou actualize testes unitários para regras de domínio.
3. Execute:

   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```

4. Verifique o diff antes de submeter:

   ```bash
   git diff --check
   git status --short
   ```

5. Abra um pull request com resumo, motivação, validações realizadas e eventuais limitações.

## Alterações sensíveis

- **USSD / transferências:** não repita automaticamente um pedido cujo resultado possa ser indeterminado. Inclua cenários de interrupção e recuperação.
- **API / WebSocket:** nunca registe tokens ou payloads sensíveis; documente mudanças de contrato e teste erros HTTP/rede.
- **Permissões / acessibilidade / suporte remoto:** explique a necessidade, preserve consentimento e valide o comportamento em dispositivo físico.
- **Licença / assinatura / workflow:** não faça commit de segredos. Não altere a chave de assinatura usada para actualizações sem um plano de migração.
- **Persistência:** considere compatibilidade com dados já existentes e inclua migração quando necessário.

## Estilo

- Kotlin com estilo oficial (`kotlin.code.style=official`).
- Prefira nomes claros e funções coesas; evite concentrar novas responsabilidades em Activities ou serviços já extensos.
- Mantenha documentação e testes alinhados com o comportamento real.
