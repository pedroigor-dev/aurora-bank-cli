package dev.pedrocosta.aurorabank.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record LedgerEntry(
        UUID id,
        Instant occurredAt,
        TransactionType type,
        Money amount,
        String description,
        String reference) {

    public LedgerEntry {
        Objects.requireNonNull(id, "O identificador do lancamento e obrigatorio.");
        Objects.requireNonNull(occurredAt, "A data do lancamento e obrigatoria.");
        Objects.requireNonNull(type, "O tipo do lancamento e obrigatorio.");
        Objects.requireNonNull(amount, "O valor do lancamento e obrigatorio.");
        description = requireText(description, "A descricao do lancamento e obrigatoria.");
        reference = requireText(reference, "A referencia do lancamento e obrigatoria.");
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
        return value.strip();
    }
}

