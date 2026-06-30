package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.EmailDetails;
import com.casdore.cas_bank.entity.Account;
import com.casdore.cas_bank.entity.LedgerEntry;
import com.casdore.cas_bank.entity.Transaction;
import com.casdore.cas_bank.entity.User;
import com.casdore.cas_bank.repository.AccountRepository;
import com.casdore.cas_bank.repository.LedgerRepository;
import com.casdore.cas_bank.repository.TransactionRepository;
import com.casdore.cas_bank.repository.UserRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.codec.Base64;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@AllArgsConstructor
@Slf4j
public class BankStatement {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LedgerRepository ledgerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EmailService emailService;

    private static final String FILE = "C:\\Users\\USER\\Documents\\me-code\\java\\java-file-system\\myStatement.pdf";
    /*
    retrieve list of transaction within a data range given an account
    generate a pdf file of transaction
    send the file via email
     */

    public List<LedgerEntry> generateStatement(String accountNumber, String startDate, String endDate) throws FileNotFoundException, DocumentException {
        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);
        Account userAccount = accountRepository.findByAccountNumber(accountNumber);
        List<LedgerEntry> ledgerEntries = ledgerRepository.findByAccount(userAccount).stream()
//                        .filter(entry -> accountNumber.equals(entry.getAccount().getAccountNumber()))
//                .filter(transaction -> accountNumber.equals(transaction.getAccountNumber()))
//                .filter(transaction -> start.isEqual(transaction.getCreatedAt().toLocalDate()))
//                .filter(transaction -> end.isEqual(transaction.getCreatedAt().toLocalDate()) )
                .filter(transaction ->
                        !transaction.getCreatedAt().toLocalDate().isBefore(start)
                                && !transaction.getCreatedAt().toLocalDate().isAfter(end)
                )
                .toList();

        User user = accountRepository.findByAccountNumber(accountNumber).getUser();

        String customerName = user.getFirstName() + " "+ user.getLastName() + " " + user.getOtherName();

        Rectangle statementSize = new com.itextpdf.text.Rectangle(PageSize.A4);
        Document document = new Document(statementSize);
        log.info("setting size of document");
        FileOutputStream outputStream = new FileOutputStream(FILE);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        PdfPTable bankInfoTable = new PdfPTable(1);
        PdfPCell bankName = new PdfPCell(new Phrase("Casdore Demo Bank"));
        bankName.setBorder(0);
        bankName.setBackgroundColor(BaseColor.BLUE);
        bankName.setPadding(20f);

        PdfPCell bankAddress = new PdfPCell(new Phrase("1, Some Address, Lagos, Nigeria."));
        bankAddress.setBorder(0);
        bankInfoTable.addCell(bankName);
        bankInfoTable.addCell(bankAddress);

        PdfPTable statementInfo = new PdfPTable(2);
        PdfPCell customerInfo = new PdfPCell(new Phrase("Start Date: " + startDate));
        customerInfo.setBorder(0);
        PdfPCell statement = new PdfPCell(new Phrase("STATEMENT OF ACCOUNT"));
        statement.setBorder(0);
        PdfPCell stopDate = new PdfPCell(new Phrase("End Date: " + endDate));
        stopDate.setBorder(0);
        PdfPCell name = new PdfPCell(new Phrase("Customer Name: "  + customerName));
        name.setBorder(0);
        PdfPCell space = new PdfPCell();
        space.setBorder(0);
        PdfPCell address = new PdfPCell(new Phrase("Customer Address " + user.getAddress()));
        address.setBorder(0);

        PdfPTable transactionTable = new PdfPTable(4);
        PdfPCell date =new PdfPCell(new Phrase("DATE"));
        date.setBackgroundColor(BaseColor.BLUE);
        date.setBorder(0);

        PdfPCell transactionType =new PdfPCell(new Phrase("TRANSACTION TYPE"));
        transactionType.setBackgroundColor(BaseColor.BLUE);
        transactionType.setBorder(0);

        PdfPCell transactionAmount =new PdfPCell(new Phrase("TRANSACTION AMOUNT"));
        transactionAmount.setBackgroundColor(BaseColor.BLUE);
        transactionAmount.setBorder(0);

        PdfPCell status =new PdfPCell(new Phrase("STATUS"));
        status.setBackgroundColor(BaseColor.BLUE);
        status.setBorder(0);

        transactionTable.addCell(date);
        transactionTable.addCell(transactionType);
        transactionTable.addCell(transactionAmount);
        transactionTable.addCell(status);

        ledgerEntries.forEach(transaction -> {
            transactionTable.addCell(new Phrase(transaction.getCreatedAt().toString()));
            transactionTable.addCell(new Phrase(transaction.getEntryType().name()));
            transactionTable.addCell(new Phrase(transaction.getAmount().toString()));
            transactionTable.addCell(new Phrase(transaction.getStatus().toString()));
        });

        statementInfo.addCell(customerInfo);
        statementInfo.addCell(statement);
        statementInfo.addCell(endDate);
        statementInfo.addCell(name);
        statementInfo.addCell(space);
        statementInfo.addCell(address);
        statementInfo.addCell(space);

        document.add(bankInfoTable);
        document.add(statementInfo);
        document.add(transactionTable);
        document.close();
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("STATEMENT OF ACCOUNT")
                .messageBody("Kindly find your requested account statement attached!")
                .attachment(FILE)
                .build();
        emailService.sendEmailWithAttachment(emailDetails);
        return ledgerEntries;

    }

}
