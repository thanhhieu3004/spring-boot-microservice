package com.service.payment.invoice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.invoice.entity.InvoiceEntity;
import com.service.payment.invoice.request.InvoiceCreateRequest;
import com.service.payment.invoice.response.InvoiceDto;
import com.service.payment.invoice.service.InvoiceService;
import com.service.payment.repsonse.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/invoice")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceService service;

    @PostMapping("/direct")
    public ResponseEntity<?> processDirect(@RequestBody InvoiceCreateRequest request) {
        try {
            ApiResponse<InvoiceDto> apiResponse = ApiResponse.<InvoiceDto>builder()
                    .body(service.processDirect(request))
                    .message("Tạo hóa đơn thanh toán tiền mặt thành công")
                    .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<InvoiceDto> apiResponse = ApiResponse.<InvoiceDto>builder()
                    .body(null)
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @PostMapping("/online")
    public ResponseEntity<?> processOnline(@RequestBody InvoiceCreateRequest request,
            @RequestParam(required = false, defaultValue = "VIETQR") String provider,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        try {
            ApiResponse<Map<?, ?>> apiResponse = ApiResponse.<Map<?, ?>>builder()
                    .body(service.processOnline(request, provider, idempotencyKey,
                            httpRequest.getRemoteAddr()))
                    .message("Tạo hóa đơn thanh toán online thành công, vui lòng hoàn tất thanh toán")
                    .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<Map<?, ?>> apiResponse = ApiResponse.<Map<?, ?>>builder()
                    .body(null)
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/confirm")
    public ResponseEntity<?> confirmPaidDirect(@RequestParam Long invoiceId) {
        try {
            ApiResponse<Boolean> apiResponse = ApiResponse.<Boolean>builder()
                    .body(service.confirmPaidDirect(invoiceId))
                    .message("Xác nhận hóa đơn thanh toán tiền mặt thành công")
                    .build();
            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<Boolean> apiResponse = ApiResponse.<Boolean>builder()
                    .body(false)
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/customer/{customerPhone}")
    public ResponseEntity<?> findByCustomerPhone(@PathVariable String customerPhone) {
        ApiResponse<List<InvoiceDto>> apiResponse = ApiResponse.<List<InvoiceDto>>builder()
                .body(service.findByCustomerPhone(customerPhone))
                .message("Lấy danh sách hóa đơn thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{invoiceId}")
    public ResponseEntity<?> delete(@PathVariable Long invoiceId) {
        ApiResponse<Boolean> apiResponse = ApiResponse.<Boolean>builder()
                .body(service.delete(invoiceId))
                .message("Xóa hóa đơn thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping()
    public ResponseEntity<?> findAllDto() {
        ApiResponse<List<InvoiceDto>> apiResponse = ApiResponse.<List<InvoiceDto>>builder()
                .body(service.findAllDto())
                .message("Lấy danh sách hóa đơn thành công")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

}
