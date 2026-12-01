package com.service.payment.transaction.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.payment.transaction.entity.TransactionEntity;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    TransactionEntity findByReferenceCode(String code);

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    TransactionEntity findByProviderAndProviderTransactionId(String provider, String providerTransactionId);

    TransactionEntity findFirstByInvoiceIdAndStatus(Long invoiceId, com.service.payment.transaction.entity.TransactionStatus status);
}
