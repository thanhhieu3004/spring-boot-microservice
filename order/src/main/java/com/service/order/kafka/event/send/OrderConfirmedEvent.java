package com.service.order.kafka.event.send;

import java.time.Instant;
import java.util.List;

import com.service.order.order.request.Food;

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
    private Long restaurantId;
    private Long floorId;

}
