package com.service.order.kafka.event.receive;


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
