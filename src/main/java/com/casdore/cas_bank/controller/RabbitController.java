package com.casdore.cas_bank.controller;

import com.casdore.cas_bank.dto.TransactionDto;
import com.casdore.cas_bank.service.impl.publisher.RabbitMQProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mq")
public class RabbitController {
    private RabbitMQProducer producer;

    public RabbitController(RabbitMQProducer producer) {
        this.producer = producer;
    }

//    https:://localhost:8080/api/mq/publish?message=hello
    @GetMapping("/publish")
    public ResponseEntity<String> sendMessage(@RequestParam("message") String message) {
        producer.sendMessage(message);
        return ResponseEntity.ok("Message sent to RabbitMQ...");
    }

    @PostMapping("/publish/json")
    public ResponseEntity<String> sendJsonMessage(@RequestBody TransactionDto transactionDto) {
       producer.sendJsonMessage(transactionDto);
        return ResponseEntity.ok("Message sent to RabbitMQ...");
    }
}
