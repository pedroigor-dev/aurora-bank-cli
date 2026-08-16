package dev.pedrocosta.aurorabank.application;

import dev.pedrocosta.aurorabank.domain.DomainException;

public final class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(String accountNumber) {
        super("Conta " + accountNumber + " nao encontrada.");
    }
}

