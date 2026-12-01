package com.service.menu.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.service.menu.food.service.FoodService;
import com.service.menu.kafka.receive.KitchenFoodSoldOutEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConsumerService {
    private final FoodService foodService;

    /** Bếp báo hết món -> đánh dấu SOLD_OUT và xoá cache thực đơn. */
    @KafkaListener(topics = "kitchen.food.sold_out", groupId = "menu-service", containerFactory = "foodSoldOutListenerFactory")
    public void consumeFoodSoldOut(@Payload KitchenFoodSoldOutEvent event) {
        log.info("Nhận kitchen.food.sold_out foodId={} orderId={}", event.getFoodId(), event.getOrderId());
        foodService.markSoldOut(event.getFoodId());
    }
}
