# Roteiro para publicar o Aurora Bank no LinkedIn

## Publicação 1: o problema

Comecei uma série de projetos para estudar engenharia de software além do CRUD. O primeiro é o Aurora Bank, um simulador bancário em Java 21.

A parte mais interessante não foi criar o menu. Foi responder a uma pergunta simples: o que acontece quando duas transferências opostas tentam bloquear as mesmas contas?

Modelei dinheiro com `BigDecimal`, mantive as regras dentro do domínio e usei locks ordenados pelo ID das contas. Assim, as threads sempre adquirem os recursos na mesma ordem. Também escrevi um teste concorrente para garantir que essa decisão não fique protegida apenas por comentário.

Código e documentação: https://github.com/pedroigor-dev/aurora-bank-cli

#Java #SoftwareEngineering #CleanArchitecture #Testes

## Publicação 2: uma decisão técnica

`double` é cômodo, mas não foi feito para representar dinheiro com precisão decimal.

No Aurora Bank, `Money` combina `BigDecimal` e `Currency`. O objeto rejeita casas decimais excedentes, impede soma entre moedas diferentes e exige valores positivos nos comandos. Um débito só fica negativo quando vira lançamento no extrato.

Esse detalhe reduziu validações repetidas e deixou as assinaturas mais claras. Em vez de receber um número qualquer, o domínio recebe dinheiro.

Registrei a escolha em um ADR, junto com as consequências e os limites da solução: https://github.com/pedroigor-dev/aurora-bank-cli

#Java21 #DDD #BigDecimal #BoasPraticas

## Publicação 3: evidências de qualidade

Fechei a primeira versão do Aurora Bank com 27 testes e cobertura de linhas acima de 87%.

O número sozinho não diz muita coisa. O que me interessa é o tipo de comportamento protegido: saldo insuficiente sem alteração parcial, cheque especial, referência nos dois lados da transferência, aplicação e resgate de investimento, entrada no terminal e transferências concorrentes sem deadlock.

O build também roda Checkstyle, SpotBugs, JaCoCo e gera um SBOM CycloneDX. No GitHub, CI, CodeQL e Dependabot completam a verificação.

A documentação inclui diagramas, ADRs, modelo de ameaças e uma POC em formato acadêmico: https://github.com/pedroigor-dev/aurora-bank-cli

#JUnit #GitHubActions #DevSecOps #Portfolio

