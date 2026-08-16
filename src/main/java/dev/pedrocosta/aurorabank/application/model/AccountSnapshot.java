package dev.pedrocosta.aurorabank.application.model;

import dev.pedrocosta.aurorabank.domain.AccountType;
import dev.pedrocosta.aurorabank.domain.LedgerEntry;
import dev.pedrocosta.aurorabank.domain.Money;
import java.util.List;

public record AccountSnapshot(
        String number,
        AccountType type,
        Money balance,
        Money availableBalance,
        List<LedgerEntry> entries) {

    public AccountSnapshot {
        entries = List.copyOf(entries);
    }
}

