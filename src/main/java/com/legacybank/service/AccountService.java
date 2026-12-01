package com.legacybank.service;

import com.legacybank.dto.AccountCreateDTO;
import com.legacybank.dto.AccountResponseDTO;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponseDTO createAccount(AccountCreateDTO accountCreateDTO);

    AccountResponseDTO getAccountById(Long accountId);

    List<AccountResponseDTO> getAccountsByCustomerId(Long customerId);

    BigDecimal getBalanceByAccountId(Long accountId);
}
