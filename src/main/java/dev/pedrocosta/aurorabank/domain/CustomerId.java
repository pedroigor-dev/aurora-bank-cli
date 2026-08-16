package dev.pedrocosta.aurorabank.domain;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, "O identificador do cliente e obrigatorio.");
    }

    public static CustomerId newId() {
        return new CustomerId(UUID.randomUUID());
    }
}

