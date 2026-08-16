package dev.pedrocosta.aurorabank.application.port;

import dev.pedrocosta.aurorabank.domain.AccountNumber;

@FunctionalInterface
public interface AccountNumberGenerator {

    AccountNumber next();
}

