package com.service.order.kafka.event.receive;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder @AllArgsConstructor @NoArgsConstructor @Data
public class FoodOrderCompleteEvent {
    private Long orderId;
}
