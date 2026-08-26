package com.service.customer.kafka.receive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class PaymentConfirmedEvent {
    private int totalOrderItem; // tổng số điểm (1 món + 1 điểm)
    private String phone;
    private String fullName;
}
