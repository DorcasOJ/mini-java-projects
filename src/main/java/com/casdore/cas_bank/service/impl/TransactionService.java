package com.casdore.cas_bank.service.impl;


import com.casdore.cas_bank.dto.TransactionDto;

public interface TransactionService {
    void saveTransaction(TransactionDto transactionDto);
}
