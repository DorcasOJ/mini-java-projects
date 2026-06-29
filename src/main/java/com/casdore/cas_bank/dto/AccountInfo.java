package com.casdore.cas_bank.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountInfo {

    @Schema(
            name="User Account Name"
    )
    private String accountName;

    @Schema(
            name="User Account Balance"
    )
    private BigDecimal accountBalance;

    @Schema(
            name="User Account Number"
    )
    private String accountNumber;

    @Schema(
            name="Recipient Account Name"
    )
    private String recipientAccountName;

    @Schema(
            name="Recipient Account Number"
    )
    private String recipientAccountNumber;
}
