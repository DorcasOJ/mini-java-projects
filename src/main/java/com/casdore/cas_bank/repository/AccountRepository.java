package com.casdore.cas_bank.repository;

import com.casdore.cas_bank.entity.Account;
import com.casdore.cas_bank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
    Boolean existsByAccountNumber(String accountNumber);
    Account findByAccountNumber(String accountNumber);
    Account findByUser(User user);
    Boolean existsByUser(User user);


}
