package dev.pedrocosta.aurorabank.infrastructure;

import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import dev.pedrocosta.aurorabank.domain.DomainException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryAccountRepository implements AccountRepository {

    private final ConcurrentMap<AccountNumber, BankAccount> accounts = new ConcurrentHashMap<>();

    @Override
    public void add(BankAccount account) {
        BankAccount existing = accounts.putIfAbsent(account.number(), account);
        if (existing != null) {
            throw new DomainException("Ja existe uma conta com o numero " + account.number() + ".");
        }
    }

    @Override
    public Optional<BankAccount> findByNumber(AccountNumber accountNumber) {
        return Optional.ofNullable(accounts.get(accountNumber));
    }

    @Override
    public List<BankAccount> findAll() {
        return List.copyOf(accounts.values());
    }
}

