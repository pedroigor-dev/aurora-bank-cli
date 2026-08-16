package dev.pedrocosta.aurorabank.presentation;

import dev.pedrocosta.aurorabank.domain.AccountType;
import dev.pedrocosta.aurorabank.domain.Money;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class ConsolePresenter {

    private static final Locale PORTUGUESE_BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(PORTUGUESE_BRAZIL);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm:ss")
            .withLocale(PORTUGUESE_BRAZIL)
            .withZone(ZoneId.systemDefault());

    private ConsolePresenter() {
    }

    static String money(Money money) {
        return CURRENCY.format(money.amount())
                .replace('\u00a0', ' ')
                .replace('\u202f', ' ');
    }

    static String accountType(AccountType type) {
        return switch (type) {
            case CHECKING -> "Conta corrente";
            case SAVINGS -> "Conta poupanca";
        };
    }

    static String dateTime(Instant instant) {
        return DATE_TIME.format(instant);
    }
}
