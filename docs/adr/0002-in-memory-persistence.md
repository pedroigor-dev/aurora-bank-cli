# ADR 002: começar com persistência em memória

- Status: aceita
- Data: 16 de agosto de 2026

## Contexto

Persistir contas em arquivo ou banco de dados adicionaria serialização, migração e transações ao primeiro projeto. Essas preocupações são importantes, mas desviariam o foco inicial de modelagem, concorrência dentro do processo e testes.

## Decisão

Usar um `ConcurrentHashMap` atrás da porta `AccountRepository`. Os dados existem apenas durante a execução.

## Consequências

A aplicação começa limpa em toda execução e não deve receber dados reais. O adaptador é rápido nos testes e preserva a identidade das contas, o que permite sincronização nos agregados. Uma implementação persistente futura precisará rever a atomicidade da transferência; o lock atual não coordena processos diferentes.

