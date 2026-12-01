package com.service.kitchen.food_order.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "food_orders")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class FoodOrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private FoodOrderStatus status;

    @Column(name = "table_id")
    private Long tableId;

    @Column(name = "floor_id")
    private Long floorId;

    @Column(name = "restaurant_id")
    private Long restaurantId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_created_at")
    private Instant orderCreatedAt;

    /** Số món còn WAITING - dùng để kiểm tra hoàn thành đơn O(1) thay vì quét toàn bộ detail. */
    @Column(name = "waiting_count", nullable = false)
    @Builder.Default
    private int waitingCount = 0;


    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;
}
