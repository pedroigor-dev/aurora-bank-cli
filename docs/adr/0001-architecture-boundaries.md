# ADR 001: separar domínio, aplicação, infraestrutura e apresentação

- Status: aceita
- Data: 16 de agosto de 2026

## Contexto

O projeto precisava mostrar regras bancárias sem acoplá-las ao terminal ou a uma biblioteca específica. Colocar leitura de teclado, cálculo de saldo e armazenamento na mesma classe deixaria a primeira versão rápida, mas tornaria os testes e a evolução desnecessariamente difíceis.

## Decisão

O código foi dividido em quatro áreas. O domínio contém as invariantes. A aplicação coordena os casos de uso por meio de portas. Infraestrutura implementa essas portas. Apresentação cuida somente da conversa com o usuário.

## Consequências

Os testes exercitam as regras sem simular teclado. A persistência pode ser trocada sem mover as regras para outro lugar. Em contrapartida, há mais classes do que uma solução procedural teria. Para esta POC, esse custo é aceitável porque as fronteiras são parte do que está sendo estudado.

