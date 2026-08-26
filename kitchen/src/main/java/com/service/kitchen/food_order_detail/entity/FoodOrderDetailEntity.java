package com.service.kitchen.food_order_detail.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "food_order_details")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class FoodOrderDetailEntity {
    @EmbeddedId
    private FoodOrderDetailId id;

    @Column(name = "food_name")
    private String foodName;

    @Column
    private int quantity;

    @Column
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private DetailStatus status;
}
