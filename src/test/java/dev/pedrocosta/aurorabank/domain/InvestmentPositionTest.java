package dev.pedrocosta.aurorabank.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InvestmentPositionTest {

    private static final Instant INVESTED_AT = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void shouldKeepThePrincipalOnTheApplicationDate() {
        InvestmentPosition position = position("1000.00", "0.1200");

        assertThat(position.estimatedValueAt(INVESTED_AT)).isEqualTo(Money.brl("1000.00"));
    }

    @Test
    void shouldCompoundTheEstimatedDailyReturn() {
        InvestmentPosition position = position("1000.00", "0.1200");

        Money value = position.estimatedValueAt(INVESTED_AT.plus(365, ChronoUnit.DAYS));

        assertThat(value.amount()).isGreaterThan(new BigDecimal("1127.00"));
        assertThat(value.amount()).isLessThan(new BigDecimal("1128.00"));
    }

    @Test
    void shouldRejectCalculationsBeforeTheApplication() {
        InvestmentPosition position = position("1000.00", "0.1200");

        assertThatThrownBy(() -> position.estimatedValueAt(INVESTED_AT.minusSeconds(1)))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("anterior");
    }

    @Test
    void shouldRejectNegativeRates() {
        assertThatThrownBy(() -> position("1000.00", "-0.01"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("taxa anual");
    }

    private static InvestmentPosition position(String principal, String annualRate) {
        return new InvestmentPosition(
                UUID.randomUUID(),
                InvestmentType.CDB,
                Money.brl(principal),
                new BigDecimal(annualRate),
                INVESTED_AT);
    }
}
