package dev.pedrocosta.aurorabank.infrastructure;

import dev.pedrocosta.aurorabank.application.port.AccountNumberGenerator;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import java.util.concurrent.atomic.AtomicLong;

public final class SequentialAccountNumberGenerator implements AccountNumberGenerator {

    private final String branch;
    private final AtomicLong sequence;

    public SequentialAccountNumberGenerator(String branch, long firstNumber) {
        this.branch = branch;
        this.sequence = new AtomicLong(firstNumber);
    }

    @Override
    public AccountNumber next() {
        return new AccountNumber("%s-%08d".formatted(branch, sequence.getAndIncrement()));
    }
}

