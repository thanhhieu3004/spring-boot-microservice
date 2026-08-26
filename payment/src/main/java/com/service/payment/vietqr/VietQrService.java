package com.service.payment.vietqr;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.service.payment.vietqr.response.VietQrResponse;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VietQrService {

    private final RestClient restClient;

    private final String BANK_BIN = "970436";
    private final String ACCOUNT_NUMBER = "1020406650";
    private final String ACCOUNT_NAME = "NGUYEN THANH HIEU";

    private final String CLIENT_ID = "8909d5c8-3958-4b62-a4da-3afeeee8aeaf";
    private final String API_KEY = "3cee7c62-3b58-4fb0-93c7-59d0e4bee66a";

    public VietQrService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.vietqr.io")
                .build();
    }

    public String generateVietQrUrl(BigDecimal amount, String referenceCode) {

        Map<String, Object> requestBody = Map.of(
                "accountNo", ACCOUNT_NUMBER,
                "accountName", ACCOUNT_NAME,
                "acqId", BANK_BIN,
                "amount", amount.intValue(),
                "addInfo", referenceCode,
                "format", "text",
                "template", "compact"
        );

        try {

            VietQrResponse response = restClient.post()
                    .uri("/v2/generate")
                    .header("x-client-id", CLIENT_ID)
                    .header("x-api-key", API_KEY)
                    .body(requestBody)
                    .retrieve()
                    .body(VietQrResponse.class);

            if (response != null && "00".equals(response.getCode())) {

                return response.getData().getQrDataURL();

            }

            throw new RuntimeException(
                    "Tạo VietQR thất bại: " +
                    (response != null ? response.getDesc() : "Unknown error")
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Không thể tạo mã VietQR: " + e.getMessage(),
                    e
            );
        }
    }
}