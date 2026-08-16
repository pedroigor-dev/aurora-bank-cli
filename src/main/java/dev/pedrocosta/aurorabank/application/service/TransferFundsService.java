package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.AccountNotFoundException;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.application.port.TransferReferenceGenerator;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import dev.pedrocosta.aurorabank.domain.Money;
import java.time.Clock;
import java.util.Objects;

public final class TransferFundsService {

    private final AccountRepository accounts;
    private final TransferReferenceGenerator references;
    private final Clock clock;

    public TransferFundsService(
            AccountRepository accounts,
            TransferReferenceGenerator references,
            Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.references = Objects.requireNonNull(references);
        this.clock = Objects.requireNonNull(clock);
    }

    public String transfer(AccountNumber sourceNumber, AccountNumber destinationNumber, Money amount) {
        BankAccount source = account(sourceNumber);
        BankAccount destination = account(destinationNumber);
        String reference = references.next();
        source.transferTo(destination, amount, clock.instant(), reference);
        return reference;
    }

    private BankAccount account(AccountNumber number) {
        return accounts.findByNumber(number)
                .orElseThrow(() -> new AccountNotFoundException(number.toString()));
    }
}

