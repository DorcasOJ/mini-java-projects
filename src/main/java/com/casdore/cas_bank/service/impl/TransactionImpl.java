package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.TransactionDto;
import com.casdore.cas_bank.entity.Transaction;
import com.casdore.cas_bank.repository.TransactionRepository;
import com.casdore.cas_bank.utils.TransactionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionImpl implements TransactionService{

    @Autowired
    TransactionRepository transactionRepository;

    @Override
    public void saveTransaction(TransactionDto transactionDto) {
        Transaction transaction = Transaction.builder()
                .transactionType(TransactionType.valueOf(transactionDto.getTransactionType()))
//                .accountNumber(transactionDto.getAccountNumber())
                .amount(transactionDto.getAmount())
                .status("SUCCESS")
                .build();
        transactionRepository.save(transaction);
        System.out.println("Transaction saved successfully");
    }
}
