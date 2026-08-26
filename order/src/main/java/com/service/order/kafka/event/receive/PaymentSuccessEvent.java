package com.service.order.kafka.event.receive;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data
public class PaymentSuccessEvent {
    private List<Long> orderIds;
}
