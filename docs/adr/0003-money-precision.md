# ADR 003: representar dinheiro com BigDecimal e moeda explícita

- Status: aceita
- Data: 16 de agosto de 2026

## Contexto

Tipos binários de ponto flutuante não representam muitos valores decimais de forma exata. Em uma conta bancária, um erro pequeno repetido deixa de ser pequeno.

## Decisão

Criar o value object `Money`, composto por `BigDecimal` e `Currency`. O objeto exige a escala suportada pela moeda e bloqueia operações entre moedas diferentes. Comandos financeiros exigem valores positivos. Débitos viram negativos apenas no lançamento do extrato.

## Consequências

As regras monetárias ficam centralizadas e os métodos recebem uma unidade de negócio, não um número sem contexto. O chamador precisa tratar entradas com casas decimais excedentes. No investimento, o cálculo mantém precisão alta e aplica `HALF_EVEN` quando volta a produzir dinheiro.

