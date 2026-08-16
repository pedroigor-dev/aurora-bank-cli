package dev.pedrocosta.aurorabank.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class BankAccount {

    private static final Currency BRL = Currency.getInstance("BRL");

    private final AccountId id;
    private final CustomerId customerId;
    private final AccountNumber number;
    private final AccountType type;
    private final Money overdraftLimit;
    private final List<LedgerEntry> entries = new ArrayList<>();
    private final List<InvestmentPosition> investments = new ArrayList<>();
    private Money balance;

    private BankAccount(
            AccountId id,
            CustomerId customerId,
            AccountNumber number,
            AccountType type,
            Money overdraftLimit) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.number = Objects.requireNonNull(number);
        this.type = Objects.requireNonNull(type);
        this.overdraftLimit = Objects.requireNonNull(overdraftLimit);
        this.balance = Money.zero(BRL);

        if (overdraftLimit.isNegative()) {
            throw new DomainException("O limite da conta nao pode ser negativo.");
        }
        if (type == AccountType.SAVINGS && overdraftLimit.isPositive()) {
            throw new DomainException("Conta poupanca nao possui limite de cheque especial.");
        }
    }

    public static BankAccount open(
            AccountId id,
            CustomerId customerId,
            AccountNumber number,
            AccountType type,
            Money overdraftLimit,
            Money openingDeposit,
            Instant openedAt) {
        BankAccount account = new BankAccount(id, customerId, number, type, overdraftLimit);
        if (openingDeposit.isPositive()) {
            account.credit(
                    openingDeposit,
                    TransactionType.OPENING_DEPOSIT,
                    "Deposito de abertura",
                    "OPENING",
                    openedAt);
        } else if (openingDeposit.isNegative()) {
            throw new DomainException("O deposito de abertura nao pode ser negativo.");
        }
        return account;
    }

    public synchronized void deposit(Money amount, Instant occurredAt, String description) {
        credit(amount, TransactionType.DEPOSIT, description, newReference(), occurredAt);
    }

    public synchronized void withdraw(Money amount, Instant occurredAt, String description) {
        debit(amount, TransactionType.WITHDRAWAL, description, newReference(), occurredAt);
    }

    public void transferTo(BankAccount destination, Money amount, Instant occurredAt, String reference) {
        Objects.requireNonNull(destination, "A conta de destino e obrigatoria.");
        Objects.requireNonNull(reference, "A referencia da transferencia e obrigatoria.");
        if (id.equals(destination.id)) {
            throw new DomainException("A conta de origem e destino devem ser diferentes.");
        }

        BankAccount firstLock = id.compareTo(destination.id) < 0 ? this : destination;
        BankAccount secondLock = firstLock == this ? destination : this;

        synchronized (firstLock) {
            synchronized (secondLock) {
                requireAvailableBalance(amount);
                amount.requirePositive();
                requireBrl(amount);
                destination.requireBrl(amount);

                debitUnchecked(
                        amount,
                        TransactionType.TRANSFER_OUT,
                        "Transferencia para " + destination.number,
                        reference,
                        occurredAt);
                destination.creditUnchecked(
                        amount,
                        TransactionType.TRANSFER_IN,
                        "Transferencia de " + number,
                        reference,
                        occurredAt);
            }
        }
    }

    public synchronized UUID invest(
            Money amount,
            InvestmentType investmentType,
            BigDecimal annualRate,
            Instant investedAt) {
        Objects.requireNonNull(investmentType, "O tipo do investimento e obrigatorio.");
        requireAvailableBalance(amount);
        amount.requirePositive();
        requireBrl(amount);

        UUID investmentId = UUID.randomUUID();
        InvestmentPosition position = new InvestmentPosition(
                investmentId, investmentType, amount, annualRate, investedAt);
        debitUnchecked(
                amount,
                TransactionType.INVESTMENT_APPLICATION,
                "Aplicacao em " + investmentType,
                investmentId.toString(),
                investedAt);
        investments.add(position);
        return investmentId;
    }

    public synchronized Money redeemInvestment(UUID investmentId, Instant redeemedAt) {
        InvestmentPosition position = investments.stream()
                .filter(investment -> investment.id().equals(investmentId))
                .findFirst()
                .orElseThrow(() -> new InvestmentNotFoundException(investmentId));
        Money redemptionValue = position.estimatedValueAt(redeemedAt);

        investments.remove(position);
        creditUnchecked(
                redemptionValue,
                TransactionType.INVESTMENT_REDEMPTION,
                "Resgate de " + position.type(),
                investmentId.toString(),
                redeemedAt);
        return redemptionValue;
    }

    private void credit(
            Money amount,
            TransactionType transactionType,
            String description,
            String reference,
            Instant occurredAt) {
        amount.requirePositive();
        requireBrl(amount);
        creditUnchecked(amount, transactionType, description, reference, occurredAt);
    }

    private void creditUnchecked(
            Money amount,
            TransactionType transactionType,
            String description,
            String reference,
            Instant occurredAt) {
        balance = balance.add(amount);
        entries.add(new LedgerEntry(
                UUID.randomUUID(), occurredAt, transactionType, amount, description, reference));
    }

    private void debit(
            Money amount,
            TransactionType transactionType,
            String description,
            String reference,
            Instant occurredAt) {
        amount.requirePositive();
        requireBrl(amount);
        requireAvailableBalance(amount);
        debitUnchecked(amount, transactionType, description, reference, occurredAt);
    }

    private void debitUnchecked(
            Money amount,
            TransactionType transactionType,
            String description,
            String reference,
            Instant occurredAt) {
        balance = balance.subtract(amount);
        entries.add(new LedgerEntry(
                UUID.randomUUID(), occurredAt, transactionType, amount.negate(), description, reference));
    }

    private void requireAvailableBalance(Money amount) {
        requireBrl(amount);
        if (availableBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(number.toString());
        }
    }

    private void requireBrl(Money amount) {
        if (!BRL.equals(amount.currency())) {
            throw new DomainException("A conta aceita apenas valores em reais.");
        }
    }

    private static String newReference() {
        return UUID.randomUUID().toString();
    }

    public synchronized Money availableBalance() {
        return balance.add(overdraftLimit);
    }

    public synchronized Money balance() {
        return balance;
    }

    public synchronized List<LedgerEntry> entries() {
        return List.copyOf(entries);
    }

    public synchronized List<InvestmentPosition> investments() {
        return List.copyOf(investments);
    }

    public synchronized Money portfolioValue(Instant date) {
        return investments.stream()
                .map(investment -> investment.estimatedValueAt(date))
                .reduce(Money.zero(BRL), Money::add);
    }

    public AccountId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public AccountNumber number() {
        return number;
    }

    public AccountType type() {
        return type;
    }

    public Money overdraftLimit() {
        return overdraftLimit;
    }
}
