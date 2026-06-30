package com.casdore.cas_bank.utils;

import lombok.Getter;

@Getter
public enum AccountType {
    SAVINGS("Naira"),
    CURRENT("Naira"),
    JOINT_SAVINGS("Naira"),
    BUSINESS("Naira"),
    USD("USD"),
    GBP("GBP");

    private final String currency;

    private AccountType(String currency) {
        this.currency = currency;
    }

}
