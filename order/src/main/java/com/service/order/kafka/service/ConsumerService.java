package com.service.order.kafka.service;

import java.util.List;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.order.kafka.event.receive.FoodCompleteEvent;
import com.service.order.kafka.event.receive.FoodOrderCompleteEvent;
import com.service.order.kafka.event.receive.PaymentSuccessEvent;
import com.service.order.order.entity.OrderEntity;
import com.service.order.order.entity.OrderStatus;
import com.service.order.order.service.OrderService;
import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.entity.OrderDetailStatus;
import com.service.order.order_detail.service.OrderDetailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConsumerService {
    private final ObjectMapper objectMapper;
    private final OrderDetailService orderDeltailService;
    private final OrderService orderService;

    @KafkaListener(topics = "kitchen.food.complete", groupId = "order-service-group")
    public void consumeFoodEvent(String message) {
        try {
            FoodCompleteEvent event = objectMapper.readValue(message, FoodCompleteEvent.class);
            OrderDetailEntity entity = orderDeltailService.findByIdOrderIdAndIdFoodId(event.getOrderId(),
                    event.getFoodId());
        
            entity.setStatus(OrderDetailStatus.valueOf(event.getStatus()));
            orderDeltailService.update(entity);
            
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    @KafkaListener(topics = "kitchen.foodOrder.complete", groupId = "order-service-group")
    public void consumeFoodOrderEvent(String message) {
        try {
            FoodOrderCompleteEvent event = objectMapper.readValue(message, FoodOrderCompleteEvent.class);

            OrderEntity entity = orderService.findById(event.getOrderId());
            entity.setStatus(OrderStatus.COOKED);

            orderService.save(entity);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

    }

    @KafkaListener(topics = "payment.success", groupId = "order-service-group")
    public void consumePaymentSuccess(String message) {
        try {
            PaymentSuccessEvent event = objectMapper.readValue(message, PaymentSuccessEvent.class);
            List<OrderEntity> list = orderService.findByIdIn(event.getOrderIds());
            for (OrderEntity entity : list) {
                entity.setStatus(OrderStatus.COMPLETED);
            }
            orderService.setPaidOrders(list);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
