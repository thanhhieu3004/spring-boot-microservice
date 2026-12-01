package com.service.payment.payment_webhook.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.payment.payment_webhook.entity.PaymentWebhookEntity;

@Repository
public interface PaymentWebhookRepository extends JpaRepository<PaymentWebhookEntity, Long> {
    List<PaymentWebhookEntity> findByReferenceCode(String referenceCode);
}
