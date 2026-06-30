package com.casdore.cas_bank.controller;


import com.casdore.cas_bank.dto.*;
import com.casdore.cas_bank.service.impl.BankStatement;
import com.casdore.cas_bank.service.impl.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Account Mannagement APIs")
public class userController {

    @Autowired
    UserService userService;

    @GetMapping
    public String get() {
        return "Hello Customer";
    }

    @PostMapping
    @Operation(
            summary = "Create new User Account",
            description = "Creating a new user and assigning an account ID"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 CREATED"
    )
    public BankResponse createAccount(@RequestBody UserRequest userRequest ) {
        return userService.createAccount(userRequest);
    }

    @GetMapping("balanceEnquiry")
    @Operation(
            summary = "Balance Enquiry",
            description = "Given an account number, check how much the user has"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 CREATED"
    )
    public BankResponse balanceEnquiry(@RequestParam String accountNumber) {
        return userService.balanceEnquiry(accountNumber);
    }

    @GetMapping("nameEnquiry")
    @Operation(
            summary = "Name Enquiry",
            description = "Given an account number, check the user name"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 CREATED"
    )
    public String nameEnquiry(@RequestParam String accountNumber) {
        return userService.nameEnquiry(accountNumber);
    }


    @PostMapping("credit")
    @Operation(
            summary = "Credit Account",
            description = "Given an credit account number and account, credit the account"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 CREATED"
    )
    public BankResponse creditAccount(@RequestBody CreditDebitRequest request ) {
        return userService.creditAccount(request);
    }

    @PostMapping("debit")
    @Operation(
            summary = "Debit Account",
            description = "Given an debit account number and account, debit the account"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 CREATED"
    )
    public BankResponse debitAccount(@RequestBody CreditDebitRequest request ) {
        return userService.debitAccount(request);
    }

    @PostMapping("transfer")
    @Operation(
            summary = "Transfer Funds",
            description = "Given an amount, source and destination account account number, debit the source account and credit the destination account"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 CREATED"
    )
    public BankResponse transfer(@RequestBody TransferRequest request ) {
        return userService.transfer(request);
    }
}
