package com.service.kitchen.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.service.kitchen.food_order.service.FoodOrderService;
import com.service.kitchen.kafka.receive.OrderConfirmedEvent;
import com.service.kitchen.kafka.receive.OrderDeleteEvent;
import com.service.kitchen.kafka.receive.OrderMergedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Consumer có kiểu dữ liệu. Lỗi xử lý sẽ được retry 3 lần rồi đẩy vào topic DLQ
 * tương ứng (order.confirmed.dlq, order.deleted.dlq, order.merged.dlq).
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ConsumerService {
    private final FoodOrderService foodOrderService;

    @KafkaListener(topics = "order.confirmed", groupId = "kitchen-service", containerFactory = "orderConfirmedListenerFactory")
    public void consumeOrderConfirmed(@Payload OrderConfirmedEvent event) {
        log.info("Nhận order.confirmed cho orderId={}", event.getOrderId());
        foodOrderService.create(event);
    }

    @KafkaListener(topics = "order.deleted", groupId = "kitchen-service", containerFactory = "orderDeletedListenerFactory")
    public void consumeOrderDeleteEvent(@Payload OrderDeleteEvent event) {
        log.info("Nhận order.deleted cho orderId={}", event.getOrderId());
        foodOrderService.handleOrderDeleteEvent(event.getOrderId());
    }

    @KafkaListener(topics = "order.merged", groupId = "kitchen-service", containerFactory = "orderMergedListenerFactory")
    public void consumeOrderMergedEvent(@Payload OrderMergedEvent event) {
        log.info("Nhận order.merged cho orderId={}", event.getOrderId());
        foodOrderService.handleOrderMergedEvent(event);
    }
}
