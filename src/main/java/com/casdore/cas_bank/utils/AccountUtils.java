package com.casdore.cas_bank.utils;

import java.time.Year;

public class AccountUtils {
    public static final String ACCOUNT_EXIST_CODE = "001";
    public static final String ACCOUNT_EXIST_MESSAGE = "This user already has an account created";
    public static final String ACCOUNT_CREATION_CODE = "002";
    public static final String ACCOUNT_CREATION_MESSAGE = "Account has been successfully created";
    public static final String ACCOUNT_FOUND_SUCCESS_CODE = "004";
    public static final String ACCOUNT_FOUND_SUCCESS_MESSAGE = "User Account Found";
    public static final String ACCOUNT_CREDITED_SUCCESS_CODE = "005";
    public static final String ACCOUNT_CREDITED_SUCCESS_MESSAGE = "User has been created successfully!";
    public static final String INSUFFICIENT_BALANCE_CODE = "006";
    public static final String INSUFFICIENT_BALANCE_MESSAGE = "Insufficient Balance";
    public static final String ACCOUNT_NOT_EXIST_CODE = "007";
    public static final String ACCOUNT_NOT_EXIST_MESSAGE = "Account does not exist";


    public static String generateAccountNumber() {
        String currentYear = String.valueOf(Year.now());
        int min = 100000;
        int max = 999999;
        String randNumber = String.valueOf((int) Math.floor(Math.random() * (max - min + 1) + min));
        return currentYear + randNumber;
    }
}
