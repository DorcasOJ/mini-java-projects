package com.casdore.cas_bank.service.impl.publisher;

import com.casdore.cas_bank.dto.TransactionDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQProducer {

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routing_key;

    @Value("${rabbitmq.routing.json.key}")
    private String routingJsonKey;

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(String message) {

        LOGGER.info("Message send -> {}", message);
        rabbitTemplate.convertAndSend(exchange, routing_key, message);
    }

    public void sendJsonMessage(TransactionDto transactionDto) {
        LOGGER.info("Json message sent -> {}", transactionDto.toString());
        rabbitTemplate.convertAndSend(exchange, routingJsonKey, transactionDto);
    }
}
