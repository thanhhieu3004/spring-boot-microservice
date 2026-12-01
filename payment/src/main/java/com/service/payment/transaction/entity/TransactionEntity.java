package com.service.payment.transaction.entity;

import java.math.BigDecimal;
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
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_txn_provider_ref", columnList = "provider, provider_transaction_id"),
        @Index(name = "idx_txn_idempotency_key", columnList = "idempotency_key", unique = true)
})
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "customer_name")
    private String customerName;

    @Column
    private BigDecimal totalPrice;

    @Column(name = "reference_code", unique = true)
    private String referenceCode;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column
    private String method;

    /** Nhà cung cấp thanh toán: VNPAY | MOMO | CASH | VIETQR. */
    @Column(length = 20)
    private String provider;

    /** Mã giao dịch phía nhà cung cấp (vnp_TransactionNo / transId). */
    @Column(name = "provider_transaction_id", length = 100)
    private String providerTransactionId;

    /** Client sinh ra để chống charge trùng. */
    @Column(name = "idempotency_key", length = 255, unique = true)
    private String idempotencyKey;

    @Column(name = "refund_reason", columnDefinition = "TEXT")
    private String refundReason;

    @Column(name = "refunded_amount")
    private BigDecimal refundedAmount;

    @Column(name = "refunded_at")
    private Instant refundedAt;

    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;
}
