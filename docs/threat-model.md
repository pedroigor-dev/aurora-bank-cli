# Modelo de ameaças

## Escopo atual

O Aurora Bank é uma aplicação local, demonstrativa e sem rede. Ela não autentica usuários nem persiste dados. O modelo abaixo registra riscos que aparecem se o projeto evoluir para API ou armazenamento permanente.

## Ativos

- saldo e histórico das contas;
- identidade do cliente;
- referências de transferência;
- posições e taxas de investimentos;
- registros de auditoria.

## Ameaças relevantes

| Ameaça | Exemplo | Controle necessário em uma versão conectada |
|---|---|---|
| Operação não autorizada | terceiro envia transferência | autenticação forte e autorização por conta |
| Repetição de comando | cliente reenvia a mesma requisição | chave de idempotência e registro transacional |
| Alteração parcial | débito ocorre sem crédito | transação atômica e reconciliação |
| Exposição de dados | extrato aparece em log | minimização, mascaramento e controle de acesso |
| Manipulação de taxa | taxa de investimento vem do cliente | catálogo confiável e trilha de auditoria |
| Abuso de concorrência | saques paralelos excedem saldo | locking no banco e testes de disputa |
| Dependência comprometida | pacote injeta código malicioso | SBOM, revisão e alertas do Dependabot |

## Controles presentes

O projeto já valida moeda, escala, saldo e identidade das contas. Transferências usam a mesma referência nos dois lançamentos. O pipeline executa SpotBugs, CodeQL e produz SBOM. Esses controles ajudam, mas não substituem autenticação, criptografia, auditoria persistente ou gestão de segredos.

