package com.service.kitchen.kafka.send;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class FoodCompleteEvent {
    private Long foodId;
    private Long orderId;
    private String status;
}
