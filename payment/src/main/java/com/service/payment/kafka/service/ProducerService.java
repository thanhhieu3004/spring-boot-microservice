package com.service.payment.kafka.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.payment.kafka.send.PaymentRefundedEvent;
import com.service.payment.kafka.send.PaymentSuccessEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void send(PaymentSuccessEvent event) {
        kafkaTemplate.send("payment.success", event);
    }

    public void sendRefunded(PaymentRefundedEvent event) {
        kafkaTemplate.send("payment.refunded", event);
    }
}
