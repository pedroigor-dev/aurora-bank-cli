package dev.pedrocosta.aurorabank.infrastructure;

import dev.pedrocosta.aurorabank.application.port.TransferReferenceGenerator;
import java.util.UUID;

public final class UuidTransferReferenceGenerator implements TransferReferenceGenerator {

    @Override
    public String next() {
        return UUID.randomUUID().toString();
    }
}
