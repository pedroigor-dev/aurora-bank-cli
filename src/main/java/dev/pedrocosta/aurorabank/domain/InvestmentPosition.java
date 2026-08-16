package dev.pedrocosta.aurorabank.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record InvestmentPosition(
        UUID id,
        InvestmentType type,
        Money principal,
        BigDecimal annualRate,
        Instant investedAt) {

    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");
    private static final MathContext CALCULATION_CONTEXT = MathContext.DECIMAL128;

    public InvestmentPosition {
        Objects.requireNonNull(id, "O identificador do investimento e obrigatorio.");
        Objects.requireNonNull(type, "O tipo do investimento e obrigatorio.");
        Objects.requireNonNull(principal, "O valor investido e obrigatorio.").requirePositive();
        Objects.requireNonNull(annualRate, "A taxa anual e obrigatoria.");
        Objects.requireNonNull(investedAt, "A data da aplicacao e obrigatoria.");
        if (annualRate.signum() < 0) {
            throw new DomainException("A taxa anual nao pode ser negativa.");
        }
    }

    public Money estimatedValueAt(Instant date) {
        Objects.requireNonNull(date, "A data de calculo e obrigatoria.");
        if (date.isBefore(investedAt)) {
            throw new DomainException("A data de calculo nao pode ser anterior a aplicacao.");
        }

        long elapsedDays = Duration.between(investedAt, date).toDays();
        BigDecimal dailyRate = annualRate.divide(DAYS_IN_YEAR, CALCULATION_CONTEXT);
        BigDecimal accumulationFactor = BigDecimal.ONE
                .add(dailyRate)
                .pow(Math.toIntExact(elapsedDays), CALCULATION_CONTEXT);
        BigDecimal estimatedAmount = principal.amount()
                .multiply(accumulationFactor, CALCULATION_CONTEXT)
                .setScale(principal.currency().getDefaultFractionDigits(), RoundingMode.HALF_EVEN);
        return new Money(estimatedAmount, principal.currency());
    }
}
