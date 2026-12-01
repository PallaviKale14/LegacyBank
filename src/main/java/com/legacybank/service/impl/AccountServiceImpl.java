package com.legacybank.service.impl;

import com.legacybank.dao.AccountDAO;
import com.legacybank.dao.CustomerDAO;
import com.legacybank.dto.AccountCreateDTO;
import com.legacybank.dto.AccountResponseDTO;
import com.legacybank.exception.AccountNotFoundException;
import com.legacybank.exception.AccountValidationException;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.model.Account;
import com.legacybank.model.AccountStatus;
import com.legacybank.model.AccountType;
import com.legacybank.model.Customer;
import com.legacybank.service.AccountNumberGenerator;
import com.legacybank.service.AccountService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AccountServiceImpl implements AccountService {

    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountServiceImpl(AccountDAO accountDAO,
                              CustomerDAO customerDAO,
                              AccountNumberGenerator accountNumberGenerator) {
        this.accountDAO = accountDAO;
        this.customerDAO = customerDAO;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    public AccountResponseDTO createAccount(AccountCreateDTO accountCreateDTO) {
        validate(accountCreateDTO);

        Customer customer = customerDAO.findById(accountCreateDTO.getCustomerId());
        if (customer == null) {
            throw new CustomerNotFoundException(accountCreateDTO.getCustomerId());
        }

        String accountNumber = accountNumberGenerator.generateAccountNumber();
        if (accountNumber == null || accountNumber.trim().length() == 0) {
            throw new IllegalStateException("Account number generator returned an empty value.");
        }

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(accountNumber);
        account.setAccountType(accountCreateDTO.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedDate(new Date());

        return toDTO(accountDAO.save(account));
    }

    public AccountResponseDTO getAccountById(Long accountId) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new AccountNotFoundException(accountId);
        }
        return toDTO(account);
    }

    public List<AccountResponseDTO> getAccountsByCustomerId(Long customerId) {
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException(customerId);
        }

        List<Account> accounts = accountDAO.findByCustomerId(customerId);
        List<AccountResponseDTO> accountDTOs =
                new ArrayList<AccountResponseDTO>(accounts.size());
        for (Account account : accounts) {
            accountDTOs.add(toDTO(account));
        }
        return accountDTOs;
    }

    public BigDecimal getBalanceByAccountId(Long accountId) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            throw new AccountNotFoundException(accountId);
        }
        return account.getBalance();
    }

    private void validate(AccountCreateDTO accountCreateDTO) {
        if (accountCreateDTO == null) {
            throw new AccountValidationException("Account request body is required.");
        }
        if (accountCreateDTO.getCustomerId() == null) {
            throw new AccountValidationException("customerId is required.");
        }
        AccountType accountType = accountCreateDTO.getAccountType();
        if (accountType != AccountType.SAVINGS && accountType != AccountType.CURRENT) {
            throw new AccountValidationException("accountType must be SAVINGS or CURRENT.");
        }
    }

    private AccountResponseDTO toDTO(Account account) {
        AccountResponseDTO accountDTO = new AccountResponseDTO();
        accountDTO.setAccountId(account.getAccountId());
        accountDTO.setAccountNumber(account.getAccountNumber());
        accountDTO.setCustomerId(account.getCustomer().getCustomerId());
        accountDTO.setAccountType(account.getAccountType());
        accountDTO.setBalance(account.getBalance());
        accountDTO.setStatus(account.getStatus());
        accountDTO.setCreatedDate(account.getCreatedDate());
        return accountDTO;
    }
}
