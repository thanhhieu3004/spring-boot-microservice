package com.service.reservation.kafka.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.reservation.kafka.event.ReserveEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendEventToOrder(ReserveEvent resereEvent){
        kafkaTemplate.send("reservation.confirmed", resereEvent);
    }
}
