package com.service.kitchen.kafka.service;

import lombok.RequiredArgsConstructor;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.kitchen.kafka.send.FoodCompleteEvent;
import com.service.kitchen.kafka.send.FoodOrderCompleteEvent;

@Service
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void foodCompleteEvent(FoodCompleteEvent event){
        kafkaTemplate.send("kitchen.food.complete", event);
    }

    public void foodOrderCompleteEvent(FoodOrderCompleteEvent event){
        kafkaTemplate.send("kitchen.foodOrder.complete", event);
    }
}
