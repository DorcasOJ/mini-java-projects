package com.casdore.cas_bank.service.impl;

import com.casdore.cas_bank.dto.EmailDetails;
import org.springframework.context.annotation.Bean;


public interface EmailService {
    void sendEmailAlert(EmailDetails emailDetails);
    void sendEmailWithAttachment(EmailDetails emailDetails);
}
