package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.BankResponse;
import com.casdore.cas_bank.dto.CreditDebitRequest;
import com.casdore.cas_bank.dto.EnquiryRequest;
import com.casdore.cas_bank.dto.UserRequest;

public interface UserService {
    BankResponse createAccount(UserRequest userRequest);
    BankResponse balanceEnquiry (EnquiryRequest enquiryRequest);
    String nameEnquiry(EnquiryRequest request);
    BankResponse creditAccount(CreditDebitRequest request);
}
