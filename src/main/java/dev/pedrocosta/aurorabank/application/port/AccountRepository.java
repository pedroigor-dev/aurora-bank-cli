package dev.pedrocosta.aurorabank.application.port;

import dev.pedrocosta.aurorabank.domain.AccountNumber;
import dev.pedrocosta.aurorabank.domain.BankAccount;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    void add(BankAccount account);

    Optional<BankAccount> findByNumber(AccountNumber accountNumber);

    List<BankAccount> findAll();
}

