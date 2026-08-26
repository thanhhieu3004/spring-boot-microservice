package com.service.restaurant.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.service.restaurant.kafka.event.OrderConfirmedEvent;
import com.service.restaurant.kafka.event.PaymentSuccessEvent;
import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.entity.TableStatus;
import com.service.restaurant.table.service.TableService;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class ConsumerService {
    private final TableService tableService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payment.success", groupId = "restaurant-service-group")
    public void handlePaymentSuccess(String massage) {
        try {
            PaymentSuccessEvent event = objectMapper.readValue(massage, PaymentSuccessEvent.class);
            TableEntity tableEntity = tableService.getById(event.getTableId());
            tableEntity.setStatus(TableStatus.DIRTY);
            tableService.save(tableEntity);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @KafkaListener(topics = "order.confirmed", groupId = "restaurant-service-group")
    public void handleOrderCreate(String massage){
        try {
            OrderConfirmedEvent event = objectMapper.readValue(massage, OrderConfirmedEvent.class);
            TableEntity tableEntity = tableService.findById(event.getTableId());
            tableEntity.setStatus(TableStatus.OCCUPIED);
            tableService.save(tableEntity);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
