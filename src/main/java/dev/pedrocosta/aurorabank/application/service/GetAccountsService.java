package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.AccountNotFoundException;
import dev.pedrocosta.aurorabank.application.model.AccountSnapshot;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class GetAccountsService {

    private final AccountRepository accounts;
    private final Clock clock;

    public GetAccountsService(AccountRepository accounts, Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.clock = Objects.requireNonNull(clock);
    }

    public AccountSnapshot byNumber(AccountNumber number) {
        return accounts.findByNumber(number)
                .map(account -> snapshot(account, clock.instant()))
                .orElseThrow(() -> new AccountNotFoundException(number.toString()));
    }

    public List<AccountSnapshot> all() {
        Instant valuedAt = clock.instant();
        return accounts.findAll().stream()
                .map(account -> snapshot(account, valuedAt))
                .sorted(Comparator.comparing(AccountSnapshot::number))
                .toList();
    }

    private static AccountSnapshot snapshot(BankAccount account, Instant valuedAt) {
        return new AccountSnapshot(
                account.number().toString(),
                account.type(),
                account.balance(),
                account.availableBalance(),
                account.entries(),
                account.investments(),
                account.portfolioValue(valuedAt),
                valuedAt);
    }
}
