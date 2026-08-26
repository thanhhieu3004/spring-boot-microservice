package com.service.restaurant.kafka.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.service.restaurant.kafka.event.ReservationSendEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendEvent(ReservationSendEvent event) {
        kafkaTemplate.send("reservation.confirmed", event);
    }

}
