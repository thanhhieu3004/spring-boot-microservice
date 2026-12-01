package com.service.payment.transaction.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.transaction.entity.TransactionStatus;
import com.service.payment.transaction.repository.TransactionRepository;
import com.service.payment.transaction.request.TransactionCreateRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository repository;
    private final ReferenceCodeGenerator referenceCodeGenerator;

    /**
     * Tạo transaction ở trạng thái PENDING (chưa thanh toán). Chỉ chuyển sang PAID khi
     * nhận được webhook IPN hợp lệ từ VNPAY/MoMo.
     */
    @Transactional
    public TransactionEntity create(TransactionCreateRequest request) {
        try {
            if (request.getIdempotencyKey() != null) {
                TransactionEntity existing = repository.findByIdempotencyKey(request.getIdempotencyKey())
                        .orElse(null);
                if (existing != null) {
                    return existing;
                }
            }

            TransactionEntity entity = TransactionEntity.builder()
                    .customerName(request.getCustomerName())
                    .customerPhone(request.getCustomerPhone())
                    .method(request.getMethod())
                    .provider(request.getProvider())
                    .invoiceId(request.getInvoiceId())
                    .totalPrice(request.getTotalPrice())
                    .referenceCode(referenceCodeGenerator.generate())
                    .idempotencyKey(request.getIdempotencyKey())
                    .status(TransactionStatus.PENDING)
                    .build();
            return repository.save(entity);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /** Tạo transaction đã thanh toán (dùng cho thanh toán tiền mặt đã xác nhận). */
    @Transactional
    public TransactionEntity createPaid(TransactionCreateRequest request) {
        // Idempotent: một hóa đơn chỉ có 1 transaction PAID.
        if (request.getInvoiceId() != null) {
            TransactionEntity existing = repository.findFirstByInvoiceIdAndStatus(request.getInvoiceId(),
                    TransactionStatus.PAID);
            if (existing != null) {
                return existing;
            }
        }
        TransactionEntity entity = create(request);
        if (entity.getStatus() == TransactionStatus.PENDING) {
            entity.setStatus(TransactionStatus.PAID);
            repository.save(entity);
        }
        return entity;
    }

    public TransactionEntity findById(Long transactionId) {
        return repository.findById(transactionId).orElse(null);
    }

    public TransactionEntity findByReferenceCode(String referenceCode) {
        return repository.findByReferenceCode(referenceCode);
    }

    public TransactionEntity findByProviderTransaction(String provider, String providerTransactionId) {
        return repository.findByProviderAndProviderTransactionId(provider, providerTransactionId);
    }

    public TransactionEntity findByIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return null;
        }
        return repository.findByIdempotencyKey(idempotencyKey).orElse(null);
    }

    public TransactionEntity findFirstPaidByInvoiceId(Long invoiceId) {
        return repository.findFirstByInvoiceIdAndStatus(invoiceId, TransactionStatus.PAID);
    }

    /** Chuyển trạng thái giao dịch theo state machine. */
    @Transactional
    public TransactionEntity transition(TransactionEntity entity, TransactionStatus targetStatus) {
        if (entity.getStatus() == targetStatus) {
            return entity;
        }
        if (!entity.getStatus().canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Không thể chuyển trạng thái giao dịch từ " + entity.getStatus() + " sang " + targetStatus);
        }
        entity.setStatus(targetStatus);
        return repository.save(entity);
    }

    @Transactional
    public TransactionEntity save(TransactionEntity entity) {
        return repository.save(entity);
    }

    public List<TransactionEntity> findAll() {
        return repository.findAll();
    }
}
