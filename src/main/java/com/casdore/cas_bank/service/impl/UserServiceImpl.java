package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.*;
import com.casdore.cas_bank.entity.Account;
import com.casdore.cas_bank.entity.LedgerEntry;
import com.casdore.cas_bank.entity.Transaction;
import com.casdore.cas_bank.entity.User;
import com.casdore.cas_bank.repository.AccountRepository;
import com.casdore.cas_bank.repository.LedgerRepository;
import com.casdore.cas_bank.repository.TransactionRepository;
import com.casdore.cas_bank.repository.UserRepository;
import com.casdore.cas_bank.utils.AccountType;
import com.casdore.cas_bank.utils.AccountUtils;
import com.casdore.cas_bank.utils.EntryEnum;
import com.casdore.cas_bank.utils.PaymentStatus;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Autowired
    LedgerRepository ledgerRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    TransactionService transactionService;

    private User createUser(UserRequest request) {
        if(!userRepository.existsByEmail(request.getEmail())) {
            User newUser = User.builder()
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .otherName(request.getOtherName())
                    .gender(request.getGender())
                    .address(request.getAddress())
                    .stateOfOrigin(request.getStateOfOrigin())
                    .email(request.getEmail())
                    .bvn(request.getBvn())
                    .phoneNumber((request.getPhoneNumber()))
                    .alternativePhoneNumber((request.getAlternativePhoneNumber()))

                    .build();
            User savedUser = userRepository.save(newUser);
            return savedUser;
        }
        return userRepository.findByBvn(request.getBvn());
    }

    @Override
    public BankResponse createAccount(UserRequest userRequest) {
        /*
        Create an account saving a new user to database
        Check if user already has an account
         */
        User savedUser = createUser(userRequest);
        if(accountRepository.existsByUser(savedUser)) {
          Account existingAccount = accountRepository.findByUser(savedUser);
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_EXIST_MESSAGE)
                    .accountInfo(
                            AccountInfo.builder()
                                    .accountBalance(existingAccount.getAvailableBalance())
                                    .accountNumber(existingAccount.getAccountNumber())
                                    .accountName(savedUser.getFirstName()+ " " + savedUser.getLastName()+ " "+ savedUser.getOtherName())
                                    .build()
                    )
                    .build();
        }


        Account newAccount = Account.builder()
                .user(savedUser)
                .accountType(Optional.of(userRequest.getAccountType().toUpperCase()).map(AccountType::valueOf).orElse(AccountType.SAVINGS))
                .currency(Optional.of(userRequest.getAccountType().toUpperCase()).map(value -> AccountType.valueOf(value).getCurrency()).orElse(AccountType.SAVINGS.getCurrency()))
                .accountNumber(AccountUtils.generateAccountNumber())
                .availableBalance(BigDecimal.ZERO)
                .status("ACTIVE")
                .build();
        Account savedAccount = accountRepository.save(newAccount);

        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congratulations your Account has been successfully created. \n" +
                        "Your account details:\n" +
                        "Account Name: " + savedUser.getFirstName() + " " + savedUser.getLastName() + " " + savedUser.getOtherName() + "\n" +
                        "Account Number: " + savedAccount.getAccountNumber())
                .build();
        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREATION_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREATION_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(savedAccount.getAvailableBalance())
                        .accountNumber(savedAccount.getAccountNumber())
                        .accountName(savedUser.getFirstName() + " " + savedUser.getLastName() + " " + savedUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public BankResponse balanceEnquiry(String accountNumber) {
        /*
        check if provided account number exist in the daatabase
         */
        Boolean accountExist = accountRepository.existsByAccountNumber(accountNumber);
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        Account foundAccount = accountRepository.findByAccountNumber(accountNumber);
        User foundUser = foundAccount.getUser();
        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_FOUND_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_FOUND_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundAccount.getAvailableBalance())
                        .accountNumber(foundAccount.getAccountNumber())
                        .accountName(foundUser.getFirstName() + " " + foundUser.getLastName()+ " " + foundUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public String nameEnquiry(String accountNumber) {
//        check if account exist

        Boolean accountExist = accountRepository.existsByAccountNumber(accountNumber);
        if(!accountExist) {
            return AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE;
        }
        User foundUser = accountRepository.findByAccountNumber(accountNumber).getUser();
        return foundUser.getFirstName() + " "+ foundUser.getLastName()+ " " + foundUser.getOtherName();
    }

    @Override
    public BankResponse creditAccount(CreditDebitRequest request) {
        Boolean accountExist = accountRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        Account accountToCredit = accountRepository.findByAccountNumber(request.getAccountNumber());
        BigDecimal balanceBefore = accountToCredit.getAvailableBalance();
        accountToCredit.credit(request.getAmount());
        accountRepository.save(accountToCredit);

        User accountToCreditUser = accountToCredit.getUser();
        EmailDetails creditEmailDetails = EmailDetails.builder()
                .subject("Credit Alert")
                .recipient(accountToCreditUser.getEmail())
                .messageBody("The sum of " + request.getAmount() + " has been debited from your account.\n" +
                        "Your current balance is " + accountToCredit.getAvailableBalance())
                .build();
        emailService.sendEmailAlert(creditEmailDetails);

//        save transaction
        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .senderAccount(accountToCredit)
                .build();
        Transaction savedTxn = transactionRepository.save(transaction);

        // Save Ledger Entries
        LedgerEntry senderLedger = LedgerEntry.builder()
                .transaction(savedTxn)
                .account(accountToCredit)
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .entryType(EntryEnum.CREDIT)
                .status(PaymentStatus.SUCCESS)
                .balanceAfter(accountToCredit.getAvailableBalance())
                .build();
        ledgerRepository.save(senderLedger);


        return  BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountNumber(accountToCredit.getAccountNumber())
                        .accountBalance(accountToCredit.getAvailableBalance())
                        .accountName(accountToCreditUser.getFirstName() + " " + accountToCreditUser.getLastName() + " " + accountToCreditUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public BankResponse debitAccount(CreditDebitRequest request) {
        Boolean accountExist = accountRepository.existsByAccountNumber(request.getAccountNumber());
        if(!accountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.DEBIT_ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.DEBIT_ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        Account accountToDebit = accountRepository.findByAccountNumber(request.getAccountNumber());

        BigDecimal balanceBefore = accountToDebit.getAvailableBalance();
        if (accountToDebit.getAvailableBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        } else {
            accountToDebit.debit(request.getAmount());
             accountRepository.save(accountToDebit);
            User accountToDebitUser = accountToDebit.getUser();

            EmailDetails debitEmailDetails = EmailDetails.builder()
                    .subject("Debit Alert")
                    .recipient(accountToDebitUser.getEmail())
                    .messageBody("The sum of " + request.getAmount() + " has been debited from your account.\n" +
                            "Your current balance is " + accountToDebit.getAvailableBalance())
                    .build();
            emailService.sendEmailAlert(debitEmailDetails);

            Transaction transaction = Transaction.builder()
                    .amount(request.getAmount())
                    .senderAccount(accountToDebit)
                    .build();
            Transaction savedTxn = transactionRepository.save(transaction);

            // Save Ledger Entries
            LedgerEntry senderLedger = LedgerEntry.builder()
                    .transaction(savedTxn)
                    .account(accountToDebit)
                    .amount(request.getAmount())
                    .balanceBefore(balanceBefore)
                    .entryType(EntryEnum.DEBIT)
                    .status(PaymentStatus.SUCCESS)
                    .balanceAfter(accountToDebit.getAvailableBalance())
                    .build();
            ledgerRepository.save(senderLedger);

            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                    .accountInfo(AccountInfo.builder()
                            .accountNumber(accountToDebit.getAccountNumber())
                            .accountBalance(accountToDebit.getAvailableBalance())
                            .accountName(accountToDebitUser.getFirstName() + " " + accountToDebitUser.getLastName() + " " + accountToDebitUser.getOtherName())
                            .build())
                    .build();
        }

    }

    @Override
    @Transactional
    public BankResponse transfer(TransferRequest request) {
        Account sender = Optional.ofNullable(accountRepository.findByAccountNumber(request.getSourceAccount())).orElseThrow();
        Account receiver = Optional.ofNullable(accountRepository.findByAccountNumber(request.getDestinationAccount())).orElseThrow();
        BigDecimal beforeSender = sender.getAvailableBalance();
        BigDecimal beforeReceiver = receiver.getAvailableBalance();

        if(sender.getAccountId().equals(receiver.getAccountId())) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.SAME_SENDER_AND_RECEIVER_CODE)
                    .responseMessage(AccountUtils.SAME_SENDER_AND_RECEIVER_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        sender.debit(request.getAmount());
        receiver.credit(request.getAmount());
        accountRepository.save(sender);
        accountRepository.save(receiver);

        // Save Transaction
        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .senderAccount(sender)
                .receiverAccount(receiver)
                .build();
        Transaction savedTxn = transactionRepository.save(transaction);

        // Save Ledger Entries
        LedgerEntry senderLedger = LedgerEntry.builder()
                .transaction(savedTxn)
                .account(sender)
                .amount(request.getAmount())
                .balanceBefore(beforeSender)
                .entryType(EntryEnum.DEBIT)
                .status(PaymentStatus.SUCCESS)
                .balanceAfter(sender.getAvailableBalance())
                .build();
        ledgerRepository.save(senderLedger);

        LedgerEntry receiverLedger = LedgerEntry.builder()
                .transaction(savedTxn)
                .account(receiver)
                .amount(request.getAmount())
                .balanceBefore(beforeReceiver)
                .entryType(EntryEnum.CREDIT)
                .status(PaymentStatus.SUCCESS)
                .balanceAfter(receiver.getAvailableBalance())
                .build();
        ledgerRepository.save(receiverLedger);

        User senderUser = sender.getUser();
        User receiverUser = receiver.getUser();
        return BankResponse.builder()
                            .responseCode(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_CODE)
                            .responseMessage(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_MESSAGE + ". "+ AccountUtils.ACCOUNT_REVERSAL_SUCCESS_MESSAGE)
                            .accountInfo(AccountInfo.builder()
                                    .accountName(senderUser.getFirstName() + " " + senderUser.getLastName()+ " "+ senderUser.getOtherName())
                                    .accountNumber(sender.getAccountNumber())
                                    .recipientAccountName(receiverUser.getFirstName()+ " "+ receiverUser.getLastName() + " " + receiverUser.getOtherName())
                                    .recipientAccountNumber(receiver.getAccountNumber())
                                    .accountBalance(sender.getAvailableBalance())
                                    .build())
                            .build();
    }


//    @Override
//    @Transactional
//    public BankResponse transfer(TransferRequest request) {
//
//        CreditDebitRequest debitRequest = new CreditDebitRequest(request.getSourceAccount(), request.getAmount());
//
//        BankResponse debitResponse = debitAccount(debitRequest);
//        if(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE.equals(debitResponse.getResponseCode())) {
//            CreditDebitRequest creditRequest = new CreditDebitRequest(request.getDestinationAccount(), request.getAmount());
//            BankResponse creditResponse = creditAccount(creditRequest);
//            if(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE.equals(creditResponse.getResponseCode())) {
//                return BankResponse.builder()
//                        .responseCode(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_CODE)
//                        .responseMessage(AccountUtils.ACCOUNT_TRANSFER_SUCCESS_MESSAGE)
//                        .accountInfo(AccountInfo.builder()
//                                .accountNumber(debitResponse.getAccountInfo().getAccountNumber())
//                                .accountBalance(debitResponse.getAccountInfo().getAccountBalance())
//                                .accountName(debitResponse.getAccountInfo().getAccountName())
//                                .recipientAccountName(creditResponse.getAccountInfo().getRecipientAccountName())
//                                .recipientAccountNumber(creditResponse.getAccountInfo().getAccountNumber())
//                                .build())
//                        .build();
//            }
//            else if (AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_CODE.equals(creditResponse.getResponseCode())) {
//                reverse transaction
//                credit back the debit
//                BankResponse reversalResponse = creditAccount(debitRequest);
//                if (AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE.equals(reversalResponse.getResponseCode())) {
//                    return BankResponse.builder()
//                            .responseCode(AccountUtils.ACCOUNT_REVERSAL_SUCCESS_CODE)
//                            .responseMessage(AccountUtils.CREDIT_ACCOUNT_NOT_EXIST_MESSAGE + ". "+ AccountUtils.ACCOUNT_REVERSAL_SUCCESS_MESSAGE)
//                            .accountInfo(AccountInfo.builder()
//                                    .accountNumber(reversalResponse.getAccountInfo().getAccountNumber())
//                                    .accountBalance(reversalResponse.getAccountInfo().getAccountBalance())
//                                    .accountName(reversalResponse.getAccountInfo().getAccountName())
//                                    .build())
//                            .build();
//                }
//                return reversalResponse;
//
//            } else {
//                return creditResponse;
//            }
//
//        } else {
//            return debitResponse;
//        }
//    }


}
