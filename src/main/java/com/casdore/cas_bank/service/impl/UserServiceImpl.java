package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.*;
import com.casdore.cas_bank.entity.User;
import com.casdore.cas_bank.repository.UserRepository;
import com.casdore.cas_bank.utils.AccountUtils;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    TransactionService transactionService;

    @Override
    public BankResponse createAccount(UserRequest userRequest) {
        /*
        Create an account saving a new user to database
        Check if user already has an account
         */

        if(userRepository.existsByEmail(userRequest.getEmail())) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();

        }

        User newUser = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .otherName(userRequest.getOtherName())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .stateOfOrigin(userRequest.getStateOfOrigin())
                .email(userRequest.getEmail())
                .accountBalance(BigDecimal.ZERO)
                .phoneNumber((userRequest.getPhoneNumber()))
                .alternativePhoneNumber((userRequest.getAlternativePhoneNumber()))
                .status("ACTIVE")
                .accountNumber(AccountUtils.generateAccountNumber())
                .build();

        User savedUser = userRepository.save(newUser);
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congratulations your Account has been successfully created. \n" +
                        "Your account details:\n" +
                        "Account Name: " + savedUser.getFirstName() + " " + savedUser.getLastName() + " " + savedUser.getOtherName() + "\n" +
                        "Account Number: " + savedUser.getAccountNumber())
                .build();
        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREATION_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREATION_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(savedUser.getAccountBalance())
                        .accountNumber(savedUser.getAccountNumber())
                        .accountName(savedUser.getFirstName() + " " + savedUser.getLastName() + " " + savedUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public BankResponse balanceEnquiry(EnquiryRequest request) {
        /*
        check if provided account number exist in the daatabase
         */
        Boolean accountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User foundUser = userRepository.findByAccountNumber(request.getAccountNumber());
        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_FOUND_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_FOUND_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundUser.getAccountBalance())
                        .accountNumber(foundUser.getAccountNumber())
                        .accountName(foundUser.getFirstName() + " " + foundUser.getLastName()+ " " + foundUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public String nameEnquiry(EnquiryRequest request) {
//        check if account exist

        Boolean accountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE;
        }
        User foundUser = userRepository.findByAccountNumber(request.getAccountNumber());
        return foundUser.getFirstName() + " "+ foundUser.getLastName()+ " " + foundUser.getOtherName();
    }

    @Override
    public BankResponse creditAccount(CreditDebitRequest request) {
        Boolean accountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User userToCredit = userRepository.findByAccountNumber(request.getAccountNumber());
        userToCredit.setAccountBalance(userToCredit.getAccountBalance().add(request.getAmount()));
        userRepository.save(userToCredit);

        EmailDetails creditEmailDetails = EmailDetails.builder()
                .subject("Credit Alert")
                .recipient(userToCredit.getEmail())
                .messageBody("The sum of " + request.getAmount() + " has been debited from your account.\n" +
                        "Your current balance is " + userToCredit.getAccountBalance())
                .build();
        emailService.sendEmailAlert(creditEmailDetails);

//        save transaction
        TransactionDto transaction = TransactionDto.builder()
                .accountNumber(userToCredit.getAccountNumber())
                .transactionType("CREDIT")
                .amount(request.getAmount())
                .build();
        transactionService.saveTransaction(transaction);

        return  BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountNumber(userToCredit.getAccountNumber())
                        .accountBalance(userToCredit.getAccountBalance())
                        .accountName(userToCredit.getFirstName() + " " + userToCredit.getLastName() + " " + userToCredit.getOtherName())
                        .build())
                .build();
    }

    @Override
    public BankResponse debitAccount(CreditDebitRequest request) {
        Boolean accountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.DEBIT_ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.DEBIT_ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User userToDebit = userRepository.findByAccountNumber(request.getAccountNumber());
        if (userToDebit.getAccountBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        } else {
            userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(request.getAmount()));
            userRepository.save(userToDebit);
            EmailDetails debitEmailDetails = EmailDetails.builder()
                    .subject("Debit Alert")
                    .recipient(userToDebit.getEmail())
                    .messageBody("The sum of " + request.getAmount() + " has been debited from your account.\n" +
                            "Your current balance is " + userToDebit.getAccountBalance())
                    .build();
            emailService.sendEmailAlert(debitEmailDetails);
            TransactionDto transaction = TransactionDto.builder()
                    .accountNumber(userToDebit.getAccountNumber())
                    .transactionType("DEBIT")
                    .amount(request.getAmount())
                    .build();
            transactionService.saveTransaction(transaction);

            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                    .accountInfo(AccountInfo.builder()
                            .accountNumber(userToDebit.getAccountNumber())
                            .accountBalance(userToDebit.getAccountBalance())
                            .accountName(userToDebit.getFirstName() + " " + userToDebit.getLastName() + " " + userToDebit.getOtherName())
                            .build())
                    .build();
        }

    }

    @Override
    @Transactional
    public BankResponse transfer(TransferRequest request) {
        CreditDebitRequest debitRequest = new CreditDebitRequest(request.getSourceAccount(), request.getAmount());
        BankResponse debitResponse = debitAccount(debitRequest);
        if(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE.equals(debitResponse.getResponseCode())) {
            CreditDebitRequest creditRequest = new CreditDebitRequest(request.getDestinationAccount(), request.getAmount());
            BankResponse creditResponse = creditAccount(creditRequest);
            if(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE.equals(creditResponse.getResponseCode())) {
                return BankResponse.builder()
                        .responseCode(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_CODE)
                        .responseMessage(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_MESSAGE)
                        .accountInfo(AccountInfo.builder()
                                .accountNumber(debitResponse.getAccountInfo().getAccountNumber())
                                .accountBalance(debitResponse.getAccountInfo().getAccountBalance())
                                .accountName(debitResponse.getAccountInfo().getAccountName())
                                .recipientAccountName(creditResponse.getAccountInfo().getRecipientAccountName())
                                .recipientAccountNumber(creditResponse.getAccountInfo().getAccountNumber())
                                .build())
                        .build();
            }
            else if (AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_CODE.equals(creditResponse.getResponseCode())) {
//                reverse transaction
//                credit back the debit
                BankResponse reversalResponse = creditAccount(debitRequest);
                if (AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE.equals(reversalResponse.getResponseCode())) {
                    return BankResponse.builder()
                            .responseCode(AccountUtils.ACCOUNT_REVERSAL_SUCCESS_CODE)
                            .responseMessage(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_MESSAGE + ". "+ AccountUtils.ACCOUNT_REVERSAL_SUCCESS_MESSAGE)
                            .accountInfo(AccountInfo.builder()
                                    .accountNumber(reversalResponse.getAccountInfo().getAccountNumber())
                                    .accountBalance(reversalResponse.getAccountInfo().getAccountBalance())
                                    .accountName(reversalResponse.getAccountInfo().getAccountName())
                                    .build())
                            .build();
                }
                return reversalResponse;

            } else {
                return creditResponse;
            }

        } else {
            return debitResponse;
        }
    }


}
