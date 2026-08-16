package dev.pedrocosta.aurorabank.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class BankAccountTest {

    private static final Instant NOW = Instant.parse("2026-08-16T12:00:00Z");

    @Test
    void shouldRecordTheOpeningDeposit() {
        BankAccount account = checkingAccount("0001-00000001", "250.00", "100.00");

        assertThat(account.balance()).isEqualTo(Money.brl("250.00"));
        assertThat(account.availableBalance()).isEqualTo(Money.brl("350.00"));
        assertThat(account.entries())
                .singleElement()
                .extracting(LedgerEntry::type)
                .isEqualTo(TransactionType.OPENING_DEPOSIT);
    }

    @Test
    void shouldUseTheOverdraftWithoutHidingTheNegativeBalance() {
        BankAccount account = checkingAccount("0001-00000001", "50.00", "100.00");

        account.withdraw(Money.brl("120.00"), NOW, "Conta de energia");

        assertThat(account.balance()).isEqualTo(Money.brl("-70.00"));
        assertThat(account.availableBalance()).isEqualTo(Money.brl("30.00"));
        assertThat(account.entries().getLast().amount()).isEqualTo(Money.brl("-120.00"));
    }

    @Test
    void shouldLeaveTheAccountUntouchedWhenFundsAreInsufficient() {
        BankAccount account = checkingAccount("0001-00000001", "50.00", "20.00");

        assertThatThrownBy(() -> account.withdraw(Money.brl("80.00"), NOW, "Compra"))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(account.balance()).isEqualTo(Money.brl("50.00"));
        assertThat(account.entries()).hasSize(1);
    }

    @Test
    void shouldPostBothSidesOfATransferWithTheSameReference() {
        BankAccount source = checkingAccount("0001-00000001", "500.00", "0.00");
        BankAccount destination = checkingAccount("0001-00000002", "100.00", "0.00");

        source.transferTo(destination, Money.brl("125.00"), NOW, "TRF-42");

        assertThat(source.balance()).isEqualTo(Money.brl("375.00"));
        assertThat(destination.balance()).isEqualTo(Money.brl("225.00"));
        assertThat(source.entries().getLast().reference()).isEqualTo("TRF-42");
        assertThat(destination.entries().getLast().reference()).isEqualTo("TRF-42");
    }

    @Test
    void shouldRejectTransfersToTheSameAccount() {
        BankAccount account = checkingAccount("0001-00000001", "100.00", "0.00");

        assertThatThrownBy(() -> account.transferTo(account, Money.brl("10.00"), NOW, "TRF-1"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("devem ser diferentes");
    }

    @Test
    void shouldNotDeadlockWhenTransfersRunInOppositeDirections() throws Exception {
        BankAccount first = checkingAccount("0001-00000001", "1000.00", "0.00");
        BankAccount second = checkingAccount("0001-00000002", "1000.00", "0.00");

        CompletableFuture<Void> forward = CompletableFuture.runAsync(
                () -> transferRepeatedly(first, second, "A"));
        CompletableFuture<Void> backward = CompletableFuture.runAsync(
                () -> transferRepeatedly(second, first, "B"));

        CompletableFuture.allOf(forward, backward).get(5, TimeUnit.SECONDS);

        assertThat(first.balance()).isEqualTo(Money.brl("1000.00"));
        assertThat(second.balance()).isEqualTo(Money.brl("1000.00"));
    }

    @Test
    void shouldNotAllowAnOverdraftOnSavingsAccounts() {
        assertThatThrownBy(() -> BankAccount.open(
                        AccountId.newId(),
                        CustomerId.newId(),
                        new AccountNumber("0001-00000003"),
                        AccountType.SAVINGS,
                        Money.brl("1.00"),
                        Money.brl("0.00"),
                        NOW))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("poupanca");
    }

    @Test
    void shouldMoveMoneyBetweenTheAccountAndInvestmentPortfolio() {
        BankAccount account = checkingAccount("0001-00000001", "1000.00", "0.00");

        UUID investmentId = account.invest(
                Money.brl("400.00"), InvestmentType.CDB, new BigDecimal("0.1200"), NOW);

        assertThat(account.balance()).isEqualTo(Money.brl("600.00"));
        assertThat(account.portfolioValue(NOW)).isEqualTo(Money.brl("400.00"));
        assertThat(account.investments()).singleElement().extracting(InvestmentPosition::id)
                .isEqualTo(investmentId);

        Money redeemed = account.redeemInvestment(investmentId, NOW.plus(30, ChronoUnit.DAYS));

        assertThat(redeemed).isGreaterThan(Money.brl("400.00"));
        assertThat(account.balance()).isEqualTo(Money.brl("1003.96"));
        assertThat(account.investments()).isEmpty();
        assertThat(account.entries().getLast().type()).isEqualTo(TransactionType.INVESTMENT_REDEMPTION);
    }

    @Test
    void shouldNotChangeTheBalanceWhenAnInvestmentDoesNotExist() {
        BankAccount account = checkingAccount("0001-00000001", "1000.00", "0.00");

        assertThatThrownBy(() -> account.redeemInvestment(UUID.randomUUID(), NOW))
                .isInstanceOf(InvestmentNotFoundException.class);

        assertThat(account.balance()).isEqualTo(Money.brl("1000.00"));
    }

    private static void transferRepeatedly(BankAccount source, BankAccount destination, String prefix) {
        for (int index = 0; index < 200; index++) {
            source.transferTo(destination, Money.brl("1.00"), NOW, prefix + index);
        }
    }

    private static BankAccount checkingAccount(String number, String balance, String overdraft) {
        return BankAccount.open(
                AccountId.newId(),
                CustomerId.newId(),
                new AccountNumber(number),
                AccountType.CHECKING,
                Money.brl(overdraft),
                Money.brl(balance),
                NOW);
    }
}
