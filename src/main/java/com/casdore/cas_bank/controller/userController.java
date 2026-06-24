package com.casdore.cas_bank.controller;


import com.casdore.cas_bank.dto.BankResponse;
import com.casdore.cas_bank.dto.CreditDebitRequest;
import com.casdore.cas_bank.dto.UserRequest;
import com.casdore.cas_bank.service.impl.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class userController {

    @Autowired
    UserService userService;

    @GetMapping
    public String get() {
        return "Hello World";
    }

    @PostMapping
    public BankResponse createAccount(@RequestBody UserRequest userRequest ) {
        return userService.createAccount(userRequest);
    }

    @PostMapping("credit")
    public BankResponse creditAccount(@RequestBody CreditDebitRequest request ) {
        return userService.creditAccount(request);
    }
}
