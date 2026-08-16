# Arquitetura do Aurora Bank

## Visão geral

O Aurora Bank usa quatro áreas: apresentação, aplicação, domínio e infraestrutura. A separação é pequena de propósito. Cada pasta existe porque possui uma responsabilidade diferente, não para reproduzir a estrutura de um framework.

```mermaid
flowchart TB
    subgraph Presentation["presentation"]
        Console["BankingConsole"]
        Presenter["ConsolePresenter"]
    end

    subgraph Application["application"]
        Open["OpenAccountService"]
        Move["Deposit / Withdraw / Transfer"]
        Manage["ManageInvestmentsService"]
        Query["GetAccountsService"]
        RepositoryPort["AccountRepository"]
    end

    subgraph Domain["domain"]
        Account["BankAccount"]
        Money["Money"]
        Ledger["LedgerEntry"]
        Position["InvestmentPosition"]
    end

    subgraph Infrastructure["infrastructure"]
        Memory["InMemoryAccountRepository"]
        Numbers["SequentialAccountNumberGenerator"]
        References["UuidTransferReferenceGenerator"]
    end

    Console --> Open
    Console --> Move
    Console --> Manage
    Console --> Query
    Open --> Account
    Move --> Account
    Manage --> Account
    Query --> RepositoryPort
    Open --> RepositoryPort
    Move --> RepositoryPort
    Manage --> RepositoryPort
    Memory -. implementa .-> RepositoryPort
    Account --> Money
    Account --> Ledger
    Account --> Position
```

## Fluxo de transferência

```mermaid
sequenceDiagram
    actor User as Usuário
    participant CLI as BankingConsole
    participant UseCase as TransferFundsService
    participant Repo as AccountRepository
    participant Source as Conta de origem
    participant Target as Conta de destino

    User->>CLI: origem, destino e valor
    CLI->>UseCase: transfer(...)
    UseCase->>Repo: procura origem e destino
    Repo-->>UseCase: agregados
    UseCase->>Source: transferTo(destino, valor, referência)
    Note over Source,Target: locks adquiridos pela ordem dos IDs
    Source->>Source: valida saldo e registra débito
    Source->>Target: registra crédito com a mesma referência
    Source-->>UseCase: concluído
    UseCase-->>CLI: referência da transferência
```

O método valida tudo antes de alterar os saldos. Depois da validação, débito e crédito acontecem dentro dos dois locks. O repositório em memória mantém a identidade dos agregados, portanto outras operações enxergam os mesmos objetos sincronizados.

## Fluxo de investimento

Uma aplicação reduz o saldo disponível e cria uma `InvestmentPosition`. O principal continua visível na carteira, mas não no saldo da conta. No resgate, a posição calcula o valor estimado na data, é removida da carteira e produz um crédito no extrato.

O cálculo usa capitalização diária:

```text
valor = principal * (1 + taxa_anual / 365) ^ dias_decorridos
```

Trata-se de uma aproximação didática. O sistema não modela dias úteis, impostos, taxas, carência ou regras reais de cada produto.

## Fronteiras de responsabilidade

- `domain` protege saldo, moeda, extrato, investimentos e concorrência.
- `application` coordena casos de uso e converte ausência de dados em erros com contexto.
- `infrastructure` implementa detalhes substituíveis, como armazenamento e geração de números.
- `presentation` lê comandos e formata respostas. Ela não decide se um saque é permitido.

## Evolução prevista

Uma versão com persistência deve trocar `InMemoryAccountRepository` por um adaptador transacional. A fronteira atual permite essa substituição, mas não resolve sozinha concorrência entre processos. Com banco de dados, a transferência exigirá transação, estratégia de locking e uma política clara de idempotência.

