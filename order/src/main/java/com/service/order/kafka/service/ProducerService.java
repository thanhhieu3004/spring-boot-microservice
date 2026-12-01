package com.service.order.kafka.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.order.kafka.event.send.OrderConfirmedEvent;
import com.service.order.kafka.event.send.OrderDeleteEvent;
import com.service.order.kafka.event.send.OrderMergedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrderConfirmedEvent(OrderConfirmedEvent event) {
        kafkaTemplate.send("order.confirmed", event);
    }

    public void sendOrderDeletedEvent(OrderDeleteEvent event) {
        kafkaTemplate.send("order.deleted", event);
    }

    public void sendOrderMergedEvent(OrderMergedEvent event) {
        kafkaTemplate.send("order.merged", event);
    }
}
