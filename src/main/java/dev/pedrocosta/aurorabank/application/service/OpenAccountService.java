package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.port.AccountNumberGenerator;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountId;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.AccountType;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import dev.pedrocosta.aurorabank.domain.CustomerId;
import dev.pedrocosta.aurorabank.domain.Money;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

public final class OpenAccountService {

    private final AccountRepository accounts;
    private final AccountNumberGenerator accountNumbers;
    private final Clock clock;

    public OpenAccountService(
            AccountRepository accounts,
            AccountNumberGenerator accountNumbers,
            Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.accountNumbers = Objects.requireNonNull(accountNumbers);
        this.clock = Objects.requireNonNull(clock);
    }

    public AccountNumber open(
            CustomerId customerId,
            AccountType type,
            Money overdraftLimit,
            Money openingDeposit) {
        AccountNumber number = accountNumbers.next();
        Instant now = clock.instant();
        BankAccount account = BankAccount.open(
                AccountId.newId(), customerId, number, type, overdraftLimit, openingDeposit, now);
        accounts.add(account);
        return number;
    }
}

