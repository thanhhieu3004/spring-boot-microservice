package com.service.payment.momo.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * Trang redirect người dùng sau khi thanh toán MoMo.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment/momo")
public class MoMoReturnController {

    @GetMapping({"/return", "/api/payment/momo/return"})
    public ResponseEntity<String> momoReturn(@RequestParam Map<String, String> params) {
        String resultCode = params.getOrDefault("resultCode", "");
        boolean success = "0".equals(resultCode);

        String html = """
                <!DOCTYPE html>
                <html lang="vi">
                <head><meta charset="utf-8"><title>Kết quả thanh toán MoMo</title></head>
                <body style="font-family:Arial,sans-serif;text-align:center;padding:40px">
                  <h2>%s</h2>
                  <p>Mã đơn hàng: <b>%s</b></p>
                  <p>Mã giao dịch MoMo: <b>%s</b></p>
                  <p>Số tiền: <b>%s</b> VND</p>
                  <p>%s</p>
                </body>
                </html>
                """.formatted(
                success ? "Thanh toán thành công" : "Thanh toán thất bại",
                params.getOrDefault("orderId", ""),
                params.getOrDefault("transId", ""),
                params.getOrDefault("amount", "0"),
                params.getOrDefault("message", ""));

        return ResponseEntity.ok()
                .contentType(new MediaType("text", "html", java.nio.charset.StandardCharsets.UTF_8))
                .body(html);
    }
}
