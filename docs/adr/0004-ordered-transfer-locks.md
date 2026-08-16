# ADR 004: adquirir locks de transferência em ordem estável

- Status: aceita
- Data: 16 de agosto de 2026

## Contexto

Uma transferência altera duas contas. Se a transferência A bloquear a conta 1 e esperar pela 2, enquanto a transferência B bloqueia a conta 2 e espera pela 1, nenhuma termina.

## Decisão

Comparar os identificadores das contas e sempre adquirir primeiro o lock do menor ID. O débito e o crédito acontecem enquanto os dois locks estão retidos.

## Consequências

Transferências concorrentes dentro da mesma JVM não entram nesse deadlock e nenhuma thread observa metade da operação. O teste executa transferências opostas em paralelo para proteger a decisão. O mecanismo não é distribuído e terá de ser substituído quando houver mais de um processo.

