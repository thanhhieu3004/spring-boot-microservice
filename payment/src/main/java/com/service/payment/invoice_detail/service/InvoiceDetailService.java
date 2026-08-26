package com.service.payment.invoice_detail.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.payment.invoice_detail.entity.InvoiceDetailEntity;
import com.service.payment.invoice_detail.repository.InvoiceDetailRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceDetailService {
    private final InvoiceDetailRepository repository;

    public List<InvoiceDetailEntity> createAll(List<InvoiceDetailEntity> entities){
        return repository.saveAll(entities);
    }

    public List<InvoiceDetailEntity> findByIdInvoiceId(Long invoiceId){
        return repository.findByIdInvoiceId(invoiceId);
    }
}
