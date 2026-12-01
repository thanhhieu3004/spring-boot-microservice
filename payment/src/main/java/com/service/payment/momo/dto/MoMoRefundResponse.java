package com.service.payment.momo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MoMoRefundResponse {
    private String partnerCode;
    private String orderId;
    private String requestId;
    private String transId;
    private String amount;
    private int resultCode;
    private String message;
}
