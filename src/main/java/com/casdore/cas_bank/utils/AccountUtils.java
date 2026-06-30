package com.casdore.cas_bank.utils;

import java.time.Year;

public class AccountUtils {
    public static final String ACCOUNT_EXIST_CODE = "001";
    public static final String ACCOUNT_CREATION_CODE = "002";
    public static final String ACCOUNT_FOUND_SUCCESS_CODE = "004";
    public static final String ACCOUNT_CREDITED_SUCCESS_CODE = "005";
    public static final String ACCOUNT_DEBITED_SUCCESS_CODE = "006";
    public static final String INSUFFICIENT_BALANCE_CODE = "006";
    public static final String ACCOUNT_NOT_EXIST_CODE = "007";
    public static final String DEBIT_ACCOUNT_NOT_EXIST_CODE = "008";
    public static final String CREDIT_ACCOUNT_NOT_EXIST_CODE = "009";
    public static final String ACCOUNT_TRANSFER_SUCCESS_CODE = "010";
    public static final String ACCOUNT_REVERSAL_SUCCESS_CODE = "011";
    public static final String SAME_SENDER_AND_RECEIVER_CODE = "012";



    public static final String ACCOUNT_EXIST_MESSAGE = "This user already has an account created";
    public static final String ACCOUNT_CREATION_MESSAGE = "Account has been successfully created";
    public static final String ACCOUNT_FOUND_SUCCESS_MESSAGE = "User Account Found";
    public static final String ACCOUNT_CREDITED_SUCCESS_MESSAGE = "User has been credited successfully!";
    public static final String ACCOUNT_TRANSFER_SUCCESS_MESSAGE = "Amount has been successfully transferred";
    public static final String ACCOUNT_REVERSAL_SUCCESS_MESSAGE = "Amount has been successfully reversed";
    public static final String ACCOUNT_DEBITED_SUCCESS_MESSAGE = "User has been debited successfully!";
    public static final String INSUFFICIENT_BALANCE_MESSAGE = "Insufficient Balance";
    public static final String DEBIT_ACCOUNT_NOT_EXIST_MESSAGE = "Debit Account does not exist";
    public static final String CREDIT_ACCOUNT_NOT_EXIST_MESSAGE = "Credit Account does not exit";
    public static final String ACCOUNT_NOT_EXIST_MESSAGE = "Account does not exist";
    public static final String SAME_SENDER_AND_RECEIVER_MESSAGE = "Sender is the same as receiver";


    public static String generateAccountNumber() {
        String currentYear = String.valueOf(Year.now());
        int min = 100000;
        int max = 999999;
        String randNumber = String.valueOf((int) Math.floor(Math.random() * (max - min + 1) + min));
        return currentYear + randNumber;
    }
}
