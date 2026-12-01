package com.service.customer.kafka.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.request.CustomerCreateRequest;
import com.service.customer.customer.service.CustomerService;
import com.service.customer.kafka.receive.PaymentConfirmedEvent;
import com.service.customer.loyalty_point.service.LoyaltyPointService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConsumerService {
    private final CustomerService customerService;
    private final LoyaltyPointService loyaltyPointService;

    /**
     * Tạo/cập nhật khách hàng và cộng điểm. Ném exception để ErrorHandler retry rồi
     * đẩy message lỗi vào payment.success.dlq.
     */
    @KafkaListener(topics = "payment.success", groupId = "customer-service-group", containerFactory = "paymentSuccessListenerFactory")
    public void consume(@Payload PaymentConfirmedEvent event) {
        if (event.getPhone() == null || event.getPhone().isBlank()) {
            throw new IllegalArgumentException("payment.success thiếu số điện thoại khách hàng");
        }

        CustomerEntity customerEntity = customerService.findByPhone(event.getPhone());
        if (customerEntity == null) {
            CustomerCreateRequest request = CustomerCreateRequest.builder()
                    .fullName(event.getFullName())
                    .phone(event.getPhone())
                    .build();
            customerEntity = customerService.create(request);
        }

        Long orderId = event.getOrderIds() == null || event.getOrderIds().isEmpty() ? null
                : event.getOrderIds().get(0);

        loyaltyPointService.awardForPayment(customerEntity, orderId, event.getInvoiceId(),
                event.getTotalPrice(), event.getTotalOrderItem());

        log.info("Đã xử lý payment.success cho phone={} ({} điểm)",
                event.getPhone(), loyaltyPointService.getBalance(customerEntity.getId()));
    }
}
