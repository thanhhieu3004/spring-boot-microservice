package com.service.kitchen.kafka.receive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class OrderDeleteEvent {
    private Long orderId;
}
