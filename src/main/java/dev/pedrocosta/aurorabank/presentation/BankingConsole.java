package dev.pedrocosta.aurorabank.presentation;

import dev.pedrocosta.aurorabank.application.model.AccountSnapshot;
import dev.pedrocosta.aurorabank.application.service.DepositFundsService;
import dev.pedrocosta.aurorabank.application.service.GetAccountsService;
import dev.pedrocosta.aurorabank.application.service.ManageInvestmentsService;
import dev.pedrocosta.aurorabank.application.service.TransferFundsService;
import dev.pedrocosta.aurorabank.application.service.WithdrawFundsService;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.DomainException;
import dev.pedrocosta.aurorabank.domain.InvestmentPosition;
import dev.pedrocosta.aurorabank.domain.InvestmentType;
import dev.pedrocosta.aurorabank.domain.LedgerEntry;
import dev.pedrocosta.aurorabank.domain.Money;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;
import java.util.Scanner;
import java.util.UUID;

public final class BankingConsole {

    private final Scanner input;
    private final PrintWriter output;
    private final GetAccountsService getAccounts;
    private final DepositFundsService deposits;
    private final WithdrawFundsService withdrawals;
    private final TransferFundsService transfers;
    private final ManageInvestmentsService investments;

    public BankingConsole(
            Scanner input,
            PrintWriter output,
            GetAccountsService getAccounts,
            DepositFundsService deposits,
            WithdrawFundsService withdrawals,
            TransferFundsService transfers,
            ManageInvestmentsService investments) {
        this.input = Objects.requireNonNull(input);
        this.output = Objects.requireNonNull(output);
        this.getAccounts = Objects.requireNonNull(getAccounts);
        this.deposits = Objects.requireNonNull(deposits);
        this.withdrawals = Objects.requireNonNull(withdrawals);
        this.transfers = Objects.requireNonNull(transfers);
        this.investments = Objects.requireNonNull(investments);
    }

    public void run() {
        showWelcome();
        boolean running = true;

        while (running && input.hasNextLine()) {
            showMenu();
            String option = read("Escolha uma opcao: ");
            try {
                running = handle(option);
            } catch (DomainException | IllegalArgumentException exception) {
                output.println();
                output.println("Nao foi possivel concluir: " + exception.getMessage());
            }
        }

        output.println();
        output.println("Sessao encerrada. Ate a proxima.");
    }

    private boolean handle(String option) {
        return switch (option) {
            case "1" -> {
                listAccounts();
                yield true;
            }
            case "2" -> {
                deposit();
                yield true;
            }
            case "3" -> {
                withdraw();
                yield true;
            }
            case "4" -> {
                transfer();
                yield true;
            }
            case "5" -> {
                showStatement();
                yield true;
            }
            case "6" -> {
                invest();
                yield true;
            }
            case "7" -> {
                showPortfolio();
                yield true;
            }
            case "8" -> {
                redeemInvestment();
                yield true;
            }
            case "0" -> false;
            default -> {
                output.println("Opcao desconhecida. Tente novamente.");
                yield true;
            }
        };
    }

    private void listAccounts() {
        output.println();
        output.println("CONTAS DISPONIVEIS");
        output.println("------------------");
        for (AccountSnapshot account : getAccounts.all()) {
            output.printf(
                    "%s | %-15s | saldo %s | disponivel %s%n",
                    account.number(),
                    ConsolePresenter.accountType(account.type()),
                    ConsolePresenter.money(account.balance()),
                    ConsolePresenter.money(account.availableBalance()));
        }
    }

    private void deposit() {
        AccountNumber account = readAccount("Conta para deposito: ");
        Money amount = readMoney("Valor do deposito: ");
        String description = read("Descricao: ");
        deposits.deposit(account, amount, description);
        output.println("Deposito registrado.");
    }

    private void withdraw() {
        AccountNumber account = readAccount("Conta para saque: ");
        Money amount = readMoney("Valor do saque: ");
        String description = read("Descricao: ");
        withdrawals.withdraw(account, amount, description);
        output.println("Saque registrado.");
    }

    private void transfer() {
        AccountNumber source = readAccount("Conta de origem: ");
        AccountNumber destination = readAccount("Conta de destino: ");
        Money amount = readMoney("Valor da transferencia: ");
        String reference = transfers.transfer(source, destination, amount);
        output.println("Transferencia concluida. Referencia: " + reference);
    }

    private void showStatement() {
        AccountSnapshot account = getAccounts.byNumber(readAccount("Conta para extrato: "));
        output.println();
        output.println("EXTRATO " + account.number());
        output.println("Saldo: " + ConsolePresenter.money(account.balance()));
        output.println("--------------------------------------------------------------------------");

        if (account.entries().isEmpty()) {
            output.println("Ainda nao ha movimentacoes nesta conta.");
            return;
        }

        for (LedgerEntry entry : account.entries().reversed()) {
            output.printf(
                    "%s | %-15s | %12s | %s%n",
                    ConsolePresenter.dateTime(entry.occurredAt()),
                    entry.type(),
                    ConsolePresenter.money(entry.amount()),
                    entry.description());
        }
    }

    private void invest() {
        AccountNumber account = readAccount("Conta para investimento: ");
        Money amount = readMoney("Valor da aplicacao: ");
        InvestmentType type = readInvestmentType();
        BigDecimal annualRate = readDecimal("Taxa anual estimada (ex.: 12,50): ")
                .divide(new BigDecimal("100"), MathContext.DECIMAL128);
        UUID investmentId = investments.invest(account, amount, type, annualRate);
        output.println("Aplicacao registrada. Identificador: " + investmentId);
    }

    private void showPortfolio() {
        AccountSnapshot account = getAccounts.byNumber(readAccount("Conta para carteira: "));
        output.println();
        output.println("CARTEIRA " + account.number());
        output.println("Valor estimado: " + ConsolePresenter.money(account.portfolioValue()));
        output.println("--------------------------------------------------------------------------");

        if (account.investments().isEmpty()) {
            output.println("Esta conta ainda nao possui investimentos.");
            return;
        }

        for (InvestmentPosition position : account.investments()) {
            output.printf(
                    "%s%n  %-15s | aplicado %s | estimado %s | taxa %s%%%n",
                    position.id(),
                    position.type(),
                    ConsolePresenter.money(position.principal()),
                    ConsolePresenter.money(position.estimatedValueAt(account.valuedAt())),
                    position.annualRate().multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString());
        }
    }

    private void redeemInvestment() {
        AccountNumber account = readAccount("Conta para resgate: ");
        UUID investmentId = UUID.fromString(read("Identificador do investimento: "));
        Money redeemed = investments.redeem(account, investmentId);
        output.println("Resgate concluido no valor de " + ConsolePresenter.money(redeemed) + ".");
    }

    private InvestmentType readInvestmentType() {
        output.println("1 - CDB");
        output.println("2 - Tesouro Selic");
        return switch (read("Produto: ")) {
            case "1" -> InvestmentType.CDB;
            case "2" -> InvestmentType.TREASURY_SELIC;
            default -> throw new DomainException("Produto de investimento desconhecido.");
        };
    }

    private AccountNumber readAccount(String prompt) {
        return new AccountNumber(read(prompt));
    }

    private Money readMoney(String prompt) {
        return new Money(readDecimal(prompt), java.util.Currency.getInstance("BRL"));
    }

    private BigDecimal readDecimal(String prompt) {
        String value = read(prompt);
        String normalized = value.contains(",")
                ? value.replace(".", "").replace(',', '.')
                : value;
        return new BigDecimal(normalized);
    }

    private String read(String prompt) {
        output.print(prompt);
        output.flush();
        if (!input.hasNextLine()) {
            return "";
        }
        return input.nextLine().strip();
    }

    private void showWelcome() {
        output.println("============================================================");
        output.println("                         AURORA BANK");
        output.println("              Laboratorio bancario em Java 21");
        output.println("============================================================");
        output.println("Dica: use a opcao 1 para consultar as contas de demonstracao.");
    }

    private void showMenu() {
        output.println();
        output.println("1 - Listar contas");
        output.println("2 - Depositar");
        output.println("3 - Sacar");
        output.println("4 - Transferir");
        output.println("5 - Consultar extrato");
        output.println("6 - Investir");
        output.println("7 - Consultar carteira");
        output.println("8 - Resgatar investimento");
        output.println("0 - Sair");
    }
}
