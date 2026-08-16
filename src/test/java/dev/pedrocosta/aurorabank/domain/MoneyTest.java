package dev.pedrocosta.aurorabank.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void shouldKeepTheCurrencyScaleExplicit() {
        Money money = Money.brl("19.90");

        assertThat(money.amount()).isEqualByComparingTo(new BigDecimal("19.90"));
        assertThat(money.currency()).isEqualTo(Currency.getInstance("BRL"));
    }

    @Test
    void shouldRejectFractionsThatTheCurrencyCannotRepresent() {
        assertThatThrownBy(() -> Money.brl("10.999"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("casas decimais");
    }

    @Test
    void shouldRejectArithmeticBetweenDifferentCurrencies() {
        Money reais = Money.brl("10.00");
        Money dollars = new Money(new BigDecimal("2.00"), Currency.getInstance("USD"));

        assertThatThrownBy(() -> reais.add(dollars))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("moedas diferentes");
    }

    @Test
    void shouldRequirePositiveAmountsForFinancialCommands() {
        assertThatThrownBy(() -> Money.brl("0.00").requirePositive())
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("maior que zero");
    }
}

