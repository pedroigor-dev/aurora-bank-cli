package dev.pedrocosta.aurorabank.presentation;

import static org.assertj.core.api.Assertions.assertThat;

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
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class BankingConsoleTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-08-16T15:30:00Z"), ZoneOffset.UTC);

    @Test
    void shouldListDemoAccountsAndCloseTheSession() {
        ConsoleFixture fixture = consoleWithInput("1\n0\n");

        fixture.console().run();

        assertThat(fixture.output())
                .contains("AURORA BANK")
                .contains("0001-00000001")
                .contains("R$")
                .contains("Sessao encerrada");
    }

    @Test
    void shouldCompleteATransferEnteredWithBrazilianDecimalNotation() {
        ConsoleFixture fixture = consoleWithInput("""
                4
                0001-00000001
                0001-00000002
                125,50
                5
                0001-00000002
                0
                """);

        fixture.console().run();

        assertThat(fixture.output())
                .contains("Transferencia concluida. Referencia: TRF-CONSOLE")
                .contains("R$ 1.325,50")
                .contains("Transferencia de 0001-00000001");
    }

    @Test
    void shouldExplainDomainErrorsWithoutEndingTheProgram() {
        ConsoleFixture fixture = consoleWithInput("""
                3
                0001-00000002
                2000,00
                Saque de teste
                0
                """);

        fixture.console().run();

        assertThat(fixture.output())
                .contains("Nao foi possivel concluir: Saldo insuficiente")
                .contains("Sessao encerrada");
    }

    @Test
    void shouldApplyAnInvestmentAndShowItInThePortfolio() {
        ConsoleFixture fixture = consoleWithInput("""
                6
                0001-00000001
                200,00
                1
                12,50
                7
                0001-00000001
                0
                """);

        fixture.console().run();

        assertThat(fixture.output())
                .contains("Aplicacao registrada. Identificador:")
                .contains("CARTEIRA 0001-00000001")
                .contains("CDB")
                .contains("R$ 200,00")
                .contains("12.5%");
    }

    private static ConsoleFixture consoleWithInput(String commands) {
        InMemoryAccountRepository accounts = new InMemoryAccountRepository();
        OpenAccountService openAccounts = new OpenAccountService(
                accounts, new SequentialAccountNumberGenerator("0001", 1), CLOCK);
        openAccounts.open(
                CustomerId.newId(), AccountType.CHECKING, Money.brl("500.00"), Money.brl("2500.00"));
        openAccounts.open(
                CustomerId.newId(), AccountType.SAVINGS, Money.brl("0.00"), Money.brl("1200.00"));

        StringWriter text = new StringWriter();
        BankingConsole console = new BankingConsole(
                new Scanner(commands),
                new PrintWriter(text, true),
                new GetAccountsService(accounts, CLOCK),
                new DepositFundsService(accounts, CLOCK),
                new WithdrawFundsService(accounts, CLOCK),
                new TransferFundsService(accounts, () -> "TRF-CONSOLE", CLOCK),
                new ManageInvestmentsService(accounts, CLOCK));
        return new ConsoleFixture(console, text);
    }

    private record ConsoleFixture(BankingConsole console, StringWriter writer) {

        String output() {
            return writer.toString();
        }
    }
}
