package com.service.customer.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.request.CustomerCreateRequest;
import com.service.customer.customer.service.CustomerService;
import com.service.customer.kafka.receive.PaymentConfirmedEvent;
// import com.service.customer.loyalty_point.request.LoyaltyPointCreateRequest;
// import com.service.customer.loyalty_point.service.LoyaltyPointService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConsumerService {
    private final ObjectMapper objectMapper;
    // private final LoyaltyPointService loyaltyPointService;
    private final CustomerService customerService;

    @KafkaListener(topics = "payment.success", groupId = "customer-service-group")
    public void consume(String message){
        try {
            PaymentConfirmedEvent event = objectMapper.readValue(message, PaymentConfirmedEvent.class);
            CustomerEntity customerEntity = customerService.findByPhone(event.getPhone());
            if(customerEntity == null){
                CustomerCreateRequest  request = CustomerCreateRequest.builder()
                                                .fullName(event.getFullName())
                                                .phone(event.getPhone())
                                                .build();
                customerEntity = customerService.create(request);
            }

        } catch (Exception e) {
            log.error(e.getMessage());
        }


    }
}
