package com.legacybank.service.impl;

import com.legacybank.service.AccountNumberGenerator;

import java.util.Locale;
import java.util.UUID;

public class UuidAccountNumberGenerator implements AccountNumberGenerator {

    public String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
    }
}
