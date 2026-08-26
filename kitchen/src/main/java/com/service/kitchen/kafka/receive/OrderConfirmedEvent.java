package com.service.kitchen.kafka.receive;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class OrderConfirmedEvent {
    private Long orderId;
    private Instant orderCreatedAt;
    private List<Food> foods;
    private Long tableId;
    private Long restaurantId;
    private Long floorId;
}
