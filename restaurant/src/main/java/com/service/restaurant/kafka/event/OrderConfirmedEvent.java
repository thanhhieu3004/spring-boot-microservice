package com.service.restaurant.kafka.event;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class OrderConfirmedEvent {
    private Long orderId;
    private Instant orderCreatedAt;
    private List<Food> foods;
    private Long tableId;

}
