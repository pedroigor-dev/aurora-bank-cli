package dev.pedrocosta.aurorabank.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record AccountNumber(String value) {

    private static final Pattern FORMAT = Pattern.compile("\\d{4}-\\d{8}");

    public AccountNumber {
        Objects.requireNonNull(value, "O numero da conta e obrigatorio.");
        if (!FORMAT.matcher(value).matches()) {
            throw new DomainException("O numero da conta deve seguir o formato 0001-00000001.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

