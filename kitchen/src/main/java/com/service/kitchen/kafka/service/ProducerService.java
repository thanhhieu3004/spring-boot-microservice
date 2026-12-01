package com.service.kitchen.kafka.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.kitchen.kafka.send.FoodCompleteEvent;
import com.service.kitchen.kafka.send.FoodOrderCompleteEvent;
import com.service.kitchen.kafka.send.KitchenFoodSoldOutEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /** Tên cũ: kitchen.food.complete */
    public void foodCookedEvent(FoodCompleteEvent event) {
        kafkaTemplate.send("kitchen.food.cooked", event);
    }

    /** Tên cũ: kitchen.foodOrder.complete */
    public void foodOrderCompleteEvent(FoodOrderCompleteEvent event) {
        kafkaTemplate.send("kitchen.order.completed", event);
    }

    /** Món hết: đồng bộ Order + Menu/Food Service. */
    public void foodSoldOutEvent(KitchenFoodSoldOutEvent event) {
        kafkaTemplate.send("kitchen.food.sold_out", event);
    }
}
