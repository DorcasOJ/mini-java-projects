package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.*;
import com.casdore.cas_bank.entity.Transaction;

import java.util.List;

public interface UserService {
    BankResponse createAccount(UserRequest userRequest);
    BankResponse balanceEnquiry (String accountNumber);
    String nameEnquiry(String accountNumber);
    BankResponse creditAccount(CreditDebitRequest request);
    BankResponse debitAccount(CreditDebitRequest request);
    BankResponse transfer(TransferRequest request);
}
