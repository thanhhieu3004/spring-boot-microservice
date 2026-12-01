package com.service.payment.payment_webhook.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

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

/** Lưu lại toàn bộ callback (IPN) để audit và chống xử lý trùng. */
@Entity
@Table(name = "payment_webhooks")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentWebhookEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20)
    private String provider;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(name = "reference_code")
    private String referenceCode;

    @Column(name = "signature_valid")
    private Boolean signatureValid;

    @Column
    private Boolean processed;

    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;
}
