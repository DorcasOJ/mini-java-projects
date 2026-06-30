package com.casdore.cas_bank.repository;

import com.casdore.cas_bank.entity.Transaction;
import com.casdore.cas_bank.utils.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    List<Transaction> findByTransactionType(TransactionType transactionType);
    List<Transaction> findByStatus(String status);
    List<Transaction> findByReference(String reference);
}
