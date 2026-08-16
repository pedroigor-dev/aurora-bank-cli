# Como contribuir

O repositorio aceita correcoes pequenas e propostas discutidas antes da implementacao. Para mudancas maiores, abra uma issue explicando o problema e a alternativa considerada.

## Preparando uma alteracao

1. Use Java 21.
2. Crie uma branch curta a partir de `main`.
3. Execute `./mvnw verify` antes do commit.
4. Escreva testes para regras de negocio novas ou corrigidas.
5. Explique no pull request por que a mudanca existe, nao apenas quais arquivos foram alterados.

Os commits seguem Conventional Commits, por exemplo: `feat: add savings withdrawal rule` ou `fix: preserve balance after rejected transfer`.
