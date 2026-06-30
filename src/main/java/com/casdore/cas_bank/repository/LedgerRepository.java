package com.casdore.cas_bank.repository;

import com.casdore.cas_bank.entity.Account;
import com.casdore.cas_bank.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, String> {
    List<LedgerEntry> findByAccount(Account account);

}
