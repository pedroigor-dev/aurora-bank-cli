<div align="center">

# Aurora Bank CLI

### Um simulador bancário em Java 21 que trata dinheiro como regra de negócio, não como `double`

[![CI](https://github.com/pedroigor-dev/aurora-bank-cli/actions/workflows/ci.yml/badge.svg)](https://github.com/pedroigor-dev/aurora-bank-cli/actions/workflows/ci.yml)
[![CodeQL](https://github.com/pedroigor-dev/aurora-bank-cli/actions/workflows/codeql.yml/badge.svg)](https://github.com/pedroigor-dev/aurora-bank-cli/actions/workflows/codeql.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Testes](https://img.shields.io/badge/testes-27%20passando-2ea44f)
![Cobertura](https://img.shields.io/badge/cobertura-87%25-2ea44f)
[![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue.svg)](LICENSE)

</div>

## Por que este projeto existe

Eu queria construir um sistema bancário sem começar por controller, banco de dados ou framework. A pergunta era outra: como manter saldo, extrato e transferência corretos quando duas operações acontecem ao mesmo tempo?

O resultado é uma aplicação de terminal pequena o bastante para ser entendida em uma tarde, mas com decisões que também aparecem em sistemas maiores: objetos de valor, invariantes no domínio, portas e adaptadores, transferência com lock ordenado, testes concorrentes e um pipeline que reprova o build quando a qualidade cai.

```text
============================================================
                         AURORA BANK
              Laboratorio bancario em Java 21
============================================================

1 - Listar contas             5 - Consultar extrato
2 - Depositar                 6 - Investir
3 - Sacar                     7 - Consultar carteira
4 - Transferir                8 - Resgatar investimento
0 - Sair
```

## O que já funciona

- abertura de conta corrente e poupança;
- depósito, saque e extrato com lançamentos imutáveis;
- cheque especial exclusivo para conta corrente;
- transferência atômica com a mesma referência nos dois lados;
- aplicação e resgate de CDB e Tesouro Selic simulados;
- cálculo de rendimento diário composto com `BigDecimal`;
- interface em português com valores no formato brasileiro;
- testes de domínio, aplicação, console e concorrência;
- cobertura mínima de 85% exigida pelo build;
- Checkstyle, SpotBugs, JaCoCo, CodeQL, Dependabot e SBOM CycloneDX.

## Arquitetura

```mermaid
flowchart LR
    CLI["Terminal"] --> USE["Casos de uso"]
    USE --> DOMAIN["Domínio bancário"]
    USE --> PORTS["Portas"]
    MEMORY["Adaptadores em memória"] --> PORTS

    DOMAIN --> MONEY["Money e regras de saldo"]
    DOMAIN --> LEDGER["Extrato imutável"]
    DOMAIN --> INVEST["Carteira de investimentos"]
```

A regra de dependência aponta para dentro. O domínio não conhece terminal, Maven, repositório em memória ou GitHub Actions. Essa separação deixa a troca de persistência possível sem reescrever as regras bancárias.

A explicação completa está em [arquitetura](docs/architecture.md). As decisões que mereciam contexto foram registradas como ADRs:

- [ADR 001: arquitetura em camadas e portas](docs/adr/0001-architecture-boundaries.md)
- [ADR 002: persistência em memória nesta POC](docs/adr/0002-in-memory-persistence.md)
- [ADR 003: dinheiro com BigDecimal](docs/adr/0003-money-precision.md)
- [ADR 004: lock ordenado nas transferências](docs/adr/0004-ordered-transfer-locks.md)

## Rodando localmente

Pré-requisito: JDK 21. Não é preciso instalar Maven; o wrapper faz isso de forma reproduzível.

```bash
git clone https://github.com/pedroigor-dev/aurora-bank-cli.git
cd aurora-bank-cli
./mvnw verify
java -jar target/aurora-bank-cli-1.0.0-SNAPSHOT.jar
```

No Windows:

```powershell
git clone https://github.com/pedroigor-dev/aurora-bank-cli.git
Set-Location aurora-bank-cli
.\mvnw.cmd verify
java -jar target\aurora-bank-cli-1.0.0-SNAPSHOT.jar
```

Também há uma imagem Docker:

```bash
docker build -t aurora-bank-cli .
docker run --rm -it aurora-bank-cli
```

Ao iniciar, o sistema cria duas contas de demonstração. Consulte a opção `1` antes de testar as operações.

## Qualidade verificável

`./mvnw verify` não executa apenas os testes.

| Verificação | O que ela protege |
|---|---|
| JUnit 5 + AssertJ | regras de negócio e jornadas do terminal |
| Teste concorrente | transferências opostas sem deadlock |
| JaCoCo | mínimo de 85% de cobertura de linhas |
| Checkstyle | consistência básica do código |
| SpotBugs | defeitos prováveis encontrados por análise estática |
| CycloneDX | inventário de componentes em `target/bom.json` |
| CodeQL | análise de segurança no GitHub |

O relatório HTML de cobertura fica em `target/site/jacoco/index.html` depois do build.

## Decisões que deram trabalho

### Transferir sem criar deadlock

Uma transferência precisa alterar duas contas. Se cada thread bloquear primeiro a conta de origem, duas transferências em sentidos opostos podem ficar esperando uma pela outra. O Aurora ordena os locks pelo identificador da conta. As duas threads adquirem os mesmos objetos na mesma ordem.

### Dinheiro não aceita arredondamento silencioso

`Money` exige a escala permitida pela moeda. `10.999` reais causa erro em vez de virar `11.00` sem aviso. O cálculo de investimento arredonda apenas no momento em que produz um valor monetário e usa `HALF_EVEN` de forma explícita.

### O extrato registra fatos

Cada movimentação gera um `LedgerEntry` novo. Débitos aparecem com valor negativo e transferências compartilham uma referência. A lista entregue para leitura é uma cópia imutável.

## Estrutura do repositório

```text
src/main/java/dev/pedrocosta/aurorabank/
├── domain/          regras e objetos do negócio
├── application/     casos de uso e portas
├── infrastructure/  adaptadores em memória
└── presentation/    interface de terminal

docs/
├── adr/             decisões arquiteturais
├── poc/             POC técnica em DOCX e PDF
└── architecture.md
```

## Limites conhecidos

Este projeto não é um banco real. Os dados vivem em memória e desaparecem quando a aplicação termina. Não há autenticação, integração com instituição financeira, tributação de investimentos ou garantia de rentabilidade. As taxas servem para demonstrar cálculo e modelagem.

Esses limites são deliberados. A POC concentra o primeiro projeto da série em Java, orientação a objetos, concorrência e qualidade. Persistência, autenticação e APIs entram nos próximos projetos sem fingir que já estão resolvidas aqui.

O [modelo de ameaças](docs/threat-model.md) registra o que seria necessário antes de levar a ideia para um ambiente conectado.

## Documentação

- [POC técnica em PDF](docs/poc/POC-Aurora-Bank.pdf)
- [POC técnica editável em DOCX](docs/poc/POC-Aurora-Bank.docx)
- [Arquitetura e fluxos](docs/architecture.md)
- [Roteiro de publicação no LinkedIn](docs/linkedin-post.md)
- [Como contribuir](CONTRIBUTING.md)
- [Política de segurança](SECURITY.md)

## Licença

Código disponível sob a [licença MIT](LICENSE). Criado por Pedro Igor Campos Costa como o primeiro projeto da série Projetos 2026 DEV.
