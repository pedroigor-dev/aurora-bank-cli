package dev.pedrocosta.aurorabank;

import dev.pedrocosta.aurorabank.application.service.DepositFundsService;
import dev.pedrocosta.aurorabank.application.service.GetAccountsService;
import dev.pedrocosta.aurorabank.application.service.ManageInvestmentsService;
import dev.pedrocosta.aurorabank.application.service.OpenAccountService;
import dev.pedrocosta.aurorabank.application.service.TransferFundsService;
import dev.pedrocosta.aurorabank.application.service.WithdrawFundsService;
import dev.pedrocosta.aurorabank.domain.AccountType;
import dev.pedrocosta.aurorabank.domain.CustomerId;
import dev.pedrocosta.aurorabank.domain.Money;
import dev.pedrocosta.aurorabank.infrastructure.InMemoryAccountRepository;
import dev.pedrocosta.aurorabank.infrastructure.SequentialAccountNumberGenerator;
import dev.pedrocosta.aurorabank.infrastructure.UuidTransferReferenceGenerator;
import dev.pedrocosta.aurorabank.presentation.BankingConsole;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;

public final class AuroraBankApplication {

    private AuroraBankApplication() {
    }

    public static void main(String[] args) {
        Clock clock = Clock.systemUTC();
        InMemoryAccountRepository accounts = new InMemoryAccountRepository();

        OpenAccountService openAccounts = new OpenAccountService(
                accounts, new SequentialAccountNumberGenerator("0001", 1), clock);
        seedDemoAccounts(openAccounts);

        BankingConsole console = new BankingConsole(
                new Scanner(System.in, StandardCharsets.UTF_8),
                new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true),
                new GetAccountsService(accounts, clock),
                new DepositFundsService(accounts, clock),
                new WithdrawFundsService(accounts, clock),
                new TransferFundsService(accounts, new UuidTransferReferenceGenerator(), clock),
                new ManageInvestmentsService(accounts, clock));

        console.run();
    }

    private static void seedDemoAccounts(OpenAccountService openAccounts) {
        openAccounts.open(
                CustomerId.newId(),
                AccountType.CHECKING,
                Money.brl("500.00"),
                Money.brl("2500.00"));
        openAccounts.open(
                CustomerId.newId(),
                AccountType.SAVINGS,
                Money.brl("0.00"),
                Money.brl("1200.00"));
    }
}
