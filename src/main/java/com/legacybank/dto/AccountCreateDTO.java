package com.legacybank.dto;

import com.legacybank.model.AccountType;

public class AccountCreateDTO {

    private Long customerId;
    private AccountType accountType;

    public AccountCreateDTO() {
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}
