package com.service.payment.invoice_detail.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.payment.invoice_detail.entity.InvoiceDetailEntity;
import com.service.payment.invoice_detail.entity.InvoiceDetailId;

@Repository
public interface InvoiceDetailRepository extends JpaRepository<InvoiceDetailEntity, InvoiceDetailId> {
    List<InvoiceDetailEntity> findByIdInvoiceId(Long invoiceId);

    InvoiceDetailEntity findFirstByIdOrderId(Long orderId);
}
