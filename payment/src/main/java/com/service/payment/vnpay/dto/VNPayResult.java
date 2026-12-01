package com.service.payment.vnpay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPayResult {
    @JsonProperty("vnp_ResponseCode")
    private String vnpResponseCode;

    @JsonProperty("vnp_Message")
    private String vnpMessage;

    @JsonProperty("vnp_TransactionNo")
    private String vnpTransactionNo;
}
