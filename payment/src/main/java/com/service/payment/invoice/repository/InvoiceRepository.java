package com.service.payment.invoice.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.payment.invoice.entity.InvoiceEntity;


@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {
    public List<InvoiceEntity> findByCustomerPhone(String phone);
}
