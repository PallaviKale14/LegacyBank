package com.legacybank.dto;

import java.math.BigDecimal;

public class AccountBalanceResponseDTO {

    private Long accountId;
    private BigDecimal balance;

    public AccountBalanceResponseDTO() {
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
