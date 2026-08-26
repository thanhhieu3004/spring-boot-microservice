package com.service.order.order_detail.entity;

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
@Table(name = "order_details")
@Builder @NoArgsConstructor @AllArgsConstructor @Data
public class OrderDetailEntity {
    @EmbeddedId
    private OrderDetailId id;

    @Column
    private int quantity;

    @Column
    private String foodName;

    @Column(name = "current_price")
    private BigDecimal currentPrice; 

    @Enumerated(EnumType.STRING)
    private OrderDetailStatus status;
}
