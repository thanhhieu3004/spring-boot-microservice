package com.service.payment.invoice_detail.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invoice_details")
@AllArgsConstructor @NoArgsConstructor @Builder @Data
public class InvoiceDetailEntity {
    @EmbeddedId
    private InvoiceDetailId id;

    @Column
    private BigDecimal price;
}
