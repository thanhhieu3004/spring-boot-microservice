package com.service.kitchen.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.kitchen.food_order.service.FoodOrderService;
import com.service.kitchen.kafka.receive.OrderConfirmedEvent;
import com.service.kitchen.kafka.receive.OrderDeleteEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsumerService {
    private final FoodOrderService foodOrderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order.confirmed", groupId = "kitchen-service-group")
    public void consume(String message){
        try {
            OrderConfirmedEvent event = objectMapper.readValue(message, OrderConfirmedEvent.class);
            foodOrderService.create(event);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    @KafkaListener(topics = "order.deleted", groupId = "kitchen-service-group")
    public void consumeOrderDeleteEvent(String message){
        try {
            OrderDeleteEvent event = objectMapper.readValue(message, OrderDeleteEvent.class);
            foodOrderService.handleOrderDeleteEvent(event.getOrderId());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }
}
