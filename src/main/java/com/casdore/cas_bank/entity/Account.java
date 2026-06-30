package com.casdore.cas_bank.entity;

import com.casdore.cas_bank.utils.AccountType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="account")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String accountId;

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    private String currency;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal availableBalance = BigDecimal.ZERO;

//    private BigDecimal ledgerBalance;
    private String accountNumber;
    private String status;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isFrozen = Boolean.FALSE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = Boolean.TRUE;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime modifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "senderAccount")
    @Builder.Default
    private final List<Transaction> senderTransactions = new ArrayList<>();

    @OneToMany(mappedBy = "receiverAccount")
    @Builder.Default
    private final List<Transaction> receiverTransactions = new ArrayList<>();

    @Version
    private Long version;

    @OneToMany(mappedBy = "account")
    @Builder.Default
    private List<LedgerEntry> ledgerEntries = new ArrayList<>();

    public void debit(BigDecimal amount) {
        validateAmount(amount);
        if (availableBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        if(!isActive) {
            throw new IllegalArgumentException("Account is not activated");
        }
        if(isFrozen) {
            throw new IllegalArgumentException("Account is Frozen");
        }
        availableBalance = availableBalance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        validateAmount(amount);
        availableBalance = availableBalance.add(amount);
    }

    private void validateAmount(BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount ust be greater than zero");
        }
    }
}
