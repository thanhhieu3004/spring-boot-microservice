package com.service.payment.invoice_detail.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class InvoiceDetailDto {
    private Long invoiceId;
    private Long orderId;
    private BigDecimal price;

}
