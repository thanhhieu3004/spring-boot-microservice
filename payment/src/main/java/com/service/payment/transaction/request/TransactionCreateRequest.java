package com.service.payment.transaction.request;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionCreateRequest {
    private Long invoiceId;
    private BigDecimal totalPrice;
    private String customerPhone;
    private String customerName;
    private String method;
    /** VNPAY | MOMO | CASH | VIETQR */
    private String provider;
    private String idempotencyKey;
}
