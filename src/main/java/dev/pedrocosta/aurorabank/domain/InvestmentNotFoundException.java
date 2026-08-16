package dev.pedrocosta.aurorabank.domain;

import java.util.UUID;

public final class InvestmentNotFoundException extends DomainException {

    public InvestmentNotFoundException(UUID investmentId) {
        super("Investimento " + investmentId + " nao encontrado.");
    }
}

