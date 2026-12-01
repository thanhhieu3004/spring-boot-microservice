package com.service.payment.vnpay.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.vnpay.service.VNPayService;

import lombok.RequiredArgsConstructor;

/**
 * Trang redirect người dùng sau khi thanh toán VNPAY.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment/vnpay")
public class VNPayReturnController {
    private final VNPayService vnPayService;

    @GetMapping({"/return", "/api/payment/vnpay/return"})
    public ResponseEntity<String> vnpayReturn(@RequestParam Map<String, String> params) {
        boolean valid = vnPayService.verifySignature(params);
        boolean success = valid && vnPayService.isSuccess(params);

        String html = """
                <!DOCTYPE html>
                <html lang="vi">
                <head><meta charset="utf-8"><title>Kết quả thanh toán VNPAY</title></head>
                <body style="font-family:Arial,sans-serif;text-align:center;padding:40px">
                  <h2>%s</h2>
                  <p>Mã đơn hàng: <b>%s</b></p>
                  <p>Mã giao dịch VNPAY: <b>%s</b></p>
                  <p>Số tiền: <b>%s</b> VND</p>
                  <p>%s</p>
                </body>
                </html>
                """.formatted(
                success ? "Thanh toán thành công" : "Thanh toán thất bại",
                params.getOrDefault("vnp_TxnRef", ""),
                params.getOrDefault("vnp_TransactionNo", ""),
                params.getOrDefault("vnp_Amount", "0"),
                valid ? "" : "Chữ ký không hợp lệ");

        return ResponseEntity.ok()
                .contentType(new MediaType("text", "html", java.nio.charset.StandardCharsets.UTF_8))
                .body(html);
    }
}
