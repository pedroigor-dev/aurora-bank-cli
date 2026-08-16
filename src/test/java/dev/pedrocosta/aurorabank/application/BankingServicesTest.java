package dev.pedrocosta.aurorabank.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.pedrocosta.aurorabank.application.service.DepositFundsService;
import dev.pedrocosta.aurorabank.application.service.GetAccountsService;
import dev.pedrocosta.aurorabank.application.service.ManageInvestmentsService;
import dev.pedrocosta.aurorabank.application.service.OpenAccountService;
import dev.pedrocosta.aurorabank.application.service.TransferFundsService;
import dev.pedrocosta.aurorabank.application.service.WithdrawFundsService;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.AccountType;
import dev.pedrocosta.aurorabank.domain.CustomerId;
import dev.pedrocosta.aurorabank.domain.InvestmentType;
import dev.pedrocosta.aurorabank.domain.Money;
import dev.pedrocosta.aurorabank.infrastructure.InMemoryAccountRepository;
import dev.pedrocosta.aurorabank.infrastructure.SequentialAccountNumberGenerator;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BankingServicesTest {

    private static final Instant NOW = Instant.parse("2026-08-16T15:30:00Z");

    private InMemoryAccountRepository accounts;
    private OpenAccountService openAccounts;
    private GetAccountsService getAccounts;
    private DepositFundsService deposits;
    private WithdrawFundsService withdrawals;
    private TransferFundsService transfers;
    private ManageInvestmentsService investments;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        accounts = new InMemoryAccountRepository();
        openAccounts = new OpenAccountService(
                accounts, new SequentialAccountNumberGenerator("0001", 1), clock);
        getAccounts = new GetAccountsService(accounts, clock);
        deposits = new DepositFundsService(accounts, clock);
        withdrawals = new WithdrawFundsService(accounts, clock);
        transfers = new TransferFundsService(accounts, () -> "TRF-TEST", clock);
        investments = new ManageInvestmentsService(accounts, clock);
    }

    @Test
    void shouldRunACompleteBankingFlow() {
        AccountNumber source = openCheckingAccount("500.00");
        AccountNumber destination = openCheckingAccount("100.00");

        deposits.deposit(source, Money.brl("50.00"), "Deposito no caixa");
        withdrawals.withdraw(source, Money.brl("25.00"), "Saque");
        String reference = transfers.transfer(source, destination, Money.brl("125.00"));

        assertThat(reference).isEqualTo("TRF-TEST");
        assertThat(getAccounts.byNumber(source).balance()).isEqualTo(Money.brl("400.00"));
        assertThat(getAccounts.byNumber(destination).balance()).isEqualTo(Money.brl("225.00"));
        assertThat(getAccounts.byNumber(source).entries()).hasSize(4);
    }

    @Test
    void shouldGenerateReadableSequentialAccountNumbers() {
        AccountNumber first = openCheckingAccount("0.00");
        AccountNumber second = openCheckingAccount("0.00");

        assertThat(first.toString()).isEqualTo("0001-00000001");
        assertThat(second.toString()).isEqualTo("0001-00000002");
    }

    @Test
    void shouldReturnDefensiveSnapshots() {
        AccountNumber number = openCheckingAccount("10.00");

        assertThatThrownBy(() -> getAccounts.byNumber(number).entries().clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(getAccounts.byNumber(number).entries()).hasSize(1);
    }

    @Test
    void shouldReportAnUnknownAccountWithContext() {
        AccountNumber missing = new AccountNumber("0001-99999999");

        assertThatThrownBy(() -> getAccounts.byNumber(missing))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("0001-99999999");
    }

    @Test
    void shouldListAccountsInNumberOrder() {
        openCheckingAccount("10.00");
        openCheckingAccount("20.00");

        assertThat(getAccounts.all())
                .extracting(snapshot -> snapshot.number())
                .containsExactly("0001-00000001", "0001-00000002");
    }

    @Test
    void shouldApplyAndRedeemAnInvestmentThroughTheUseCase() {
        AccountNumber account = openCheckingAccount("1000.00");

        UUID investmentId = investments.invest(
                account, Money.brl("300.00"), InvestmentType.CDB, new BigDecimal("0.11"));

        assertThat(getAccounts.byNumber(account).balance()).isEqualTo(Money.brl("700.00"));
        assertThat(getAccounts.byNumber(account).portfolioValue()).isEqualTo(Money.brl("300.00"));

        Money redeemed = investments.redeem(account, investmentId);

        assertThat(redeemed).isEqualTo(Money.brl("300.00"));
        assertThat(getAccounts.byNumber(account).balance()).isEqualTo(Money.brl("1000.00"));
    }

    private AccountNumber openCheckingAccount(String openingDeposit) {
        return openAccounts.open(
                CustomerId.newId(),
                AccountType.CHECKING,
                Money.brl("100.00"),
                Money.brl(openingDeposit));
    }
}
