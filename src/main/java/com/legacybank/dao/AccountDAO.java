package com.legacybank.dao;

import com.legacybank.model.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountDAO {

    Account save(Account account);

    Account findById(Long accountId);

    BigDecimal getBalanceByAccountId(Long accountId);

    List<Account> findByCustomerId(Long customerId);

    String generateAccountNumber();
}
