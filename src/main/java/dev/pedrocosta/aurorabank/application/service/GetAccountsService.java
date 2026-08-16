package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.AccountNotFoundException;
import dev.pedrocosta.aurorabank.application.model.AccountSnapshot;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class GetAccountsService {

    private final AccountRepository accounts;

    public GetAccountsService(AccountRepository accounts) {
        this.accounts = Objects.requireNonNull(accounts);
    }

    public AccountSnapshot byNumber(AccountNumber number) {
        return accounts.findByNumber(number)
                .map(GetAccountsService::snapshot)
                .orElseThrow(() -> new AccountNotFoundException(number.toString()));
    }

    public List<AccountSnapshot> all() {
        return accounts.findAll().stream()
                .map(GetAccountsService::snapshot)
                .sorted(Comparator.comparing(AccountSnapshot::number))
                .toList();
    }

    private static AccountSnapshot snapshot(BankAccount account) {
        return new AccountSnapshot(
                account.number().toString(),
                account.type(),
                account.balance(),
                account.availableBalance(),
                account.entries());
    }
}

