package com.service.payment.transaction.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.transaction.entity.TransactionStatus;
import com.service.payment.transaction.repository.TransactionRepository;
import com.service.payment.transaction.request.TransactionCreateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository repository;
    private final ReferenceCodeGenerator referenceCodeGenerator;

    public TransactionEntity create(TransactionCreateRequest request) {
        try {
            TransactionEntity entity = TransactionEntity.builder()
                    .customerName(request.getCustomerName())
                    .customerPhone(request.getCustomerPhone())
                    .method(request.getMethod())
                    .invoiceId(request.getInvoiceId())
                    .totalPrice(request.getTotalPrice())
                    .referenceCode(referenceCodeGenerator.generate())
                    .status(TransactionStatus.PAID) // bỏ qua bước nhận payment webhook từ bank, mặc định thanh toán
                                                       // thành công
                    .build();
            entity = repository.save(entity);
            
            return entity;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public TransactionEntity findById(Long transactionId) {
        return repository.findById(transactionId).orElse(null);
    }
    
    public List<TransactionEntity> findAll(){
        return repository.findAll();
    }
}
