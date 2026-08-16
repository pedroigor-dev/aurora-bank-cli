package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.AccountNotFoundException;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import dev.pedrocosta.aurorabank.domain.Money;
import java.time.Clock;
import java.util.Objects;

public final class WithdrawFundsService {

    private final AccountRepository accounts;
    private final Clock clock;

    public WithdrawFundsService(AccountRepository accounts, Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.clock = Objects.requireNonNull(clock);
    }

    public void withdraw(AccountNumber accountNumber, Money amount, String description) {
        account(accountNumber).withdraw(amount, clock.instant(), description);
    }

    private BankAccount account(AccountNumber number) {
        return accounts.findByNumber(number)
                .orElseThrow(() -> new AccountNotFoundException(number.toString()));
    }
}

