package com.casdore.cas_bank.controller;

import com.casdore.cas_bank.entity.LedgerEntry;
import com.casdore.cas_bank.entity.Transaction;
import com.casdore.cas_bank.service.impl.BankStatement;
import com.itextpdf.text.DocumentException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.FileNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/api/bankStatement")
@AllArgsConstructor
public class TransactionController {

    private BankStatement bankStatement;


    @GetMapping
    @Operation(
            summary = "Transfer Funds",
            description = "Generate a bankstatement given the params; account number, start date and end date"
    )
//    @ApiResponse(
//            responseCode = "200",
//            description = "Http Status 200 CREATED"
//    )
    public List<LedgerEntry> generateBankStatement(
            @RequestParam String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate ) throws DocumentException, FileNotFoundException {
        return bankStatement.generateStatement(accountNumber, startDate, endDate);
    }
}
