package dev.pedrocosta.aurorabank.application.service;

import dev.pedrocosta.aurorabank.application.AccountNotFoundException;
import dev.pedrocosta.aurorabank.application.port.AccountRepository;
import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import dev.pedrocosta.aurorabank.domain.InvestmentType;
import dev.pedrocosta.aurorabank.domain.Money;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

public final class ManageInvestmentsService {

    private final AccountRepository accounts;
    private final Clock clock;

    public ManageInvestmentsService(AccountRepository accounts, Clock clock) {
        this.accounts = Objects.requireNonNull(accounts);
        this.clock = Objects.requireNonNull(clock);
    }

    public UUID invest(
            AccountNumber accountNumber,
            Money amount,
            InvestmentType investmentType,
            BigDecimal annualRate) {
        return account(accountNumber).invest(amount, investmentType, annualRate, clock.instant());
    }

    public Money redeem(AccountNumber accountNumber, UUID investmentId) {
        return account(accountNumber).redeemInvestment(investmentId, clock.instant());
    }

    private BankAccount account(AccountNumber number) {
        return accounts.findByNumber(number)
                .orElseThrow(() -> new AccountNotFoundException(number.toString()));
    }
}
