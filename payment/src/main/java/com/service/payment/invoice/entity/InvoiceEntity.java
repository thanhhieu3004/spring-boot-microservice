package com.service.payment.invoice.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invoices")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class InvoiceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "customer_name")
    private String customerName;

    @Column
    private String status; // UNPAID, PAID, CANCELLED

    @Column
    private String method;

    @Column
    private BigDecimal totalPrice;

    @Column(name = "table_id")
    private Long tableId;

    @Column(name = "restaurant_id")
    private Long restaurantId;

    @Column(name = "floor_id")
    private Long floorId;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;

    
}
