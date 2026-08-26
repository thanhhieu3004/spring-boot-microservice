package com.service.payment.invoice.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.service.payment.invoice_detail.response.InvoiceDetailDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class InvoiceDto {
    private Long id;

    private String employeeId;
    
    private String customerPhone;

    private String customerName;

    private String status;

    private String method;

    private Long tableId;

    private Long restaurantId;

    private Long floorId;
    
    private BigDecimal totalPrice;

    
    private Instant updatedAt;

    private Instant createdAt;

    private List<InvoiceDetailDto> lDetailDtos;
}
