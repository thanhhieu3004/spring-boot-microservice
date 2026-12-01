package com.service.customer.loyalty_point.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loyalty_points", indexes = {
        @Index(name = "idx_loyalty_customer", columnList = "customer_id"),
        @Index(name = "idx_loyalty_invoice", columnList = "invoice_id", unique = true),
        @Index(name = "idx_loyalty_order", columnList = "order_id")
})
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoyaltyPointEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    /** Điểm cộng/trừ. Có thể âm khi đổi điểm. */
    @Column(nullable = false)
    private int point;

    @Column(name = "order_id")
    private Long orderId;

    /** Dùng để chống cộng điểm trùng khi Kafka giao lại message. */
    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column
    private String reason;

    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;
}
