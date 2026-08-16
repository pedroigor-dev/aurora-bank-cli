package dev.pedrocosta.aurorabank.application.port;

@FunctionalInterface
public interface TransferReferenceGenerator {

    String next();
}

