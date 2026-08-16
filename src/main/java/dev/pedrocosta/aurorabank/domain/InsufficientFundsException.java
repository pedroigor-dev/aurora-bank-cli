package dev.pedrocosta.aurorabank.domain;

public final class InsufficientFundsException extends DomainException {

    public InsufficientFundsException(String accountNumber) {
        super("Saldo insuficiente na conta " + accountNumber + ".");
    }
}

