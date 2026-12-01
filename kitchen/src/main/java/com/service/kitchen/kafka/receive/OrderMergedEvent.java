package com.service.kitchen.kafka.receive;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát khi Order Service gộp nhiều đơn cùng bàn. Bếp xoá các đơn đã gộp và đồng bộ
 * lại đơn đích.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderMergedEvent {
    private Long orderId;
    private List<Long> mergedOrderIds;
    private List<Food> foods;
    private Long tableId;
    private Long restaurantId;
    private Long floorId;
    private Instant orderCreatedAt;
}
