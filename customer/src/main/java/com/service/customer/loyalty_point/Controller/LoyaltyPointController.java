package com.service.customer.loyalty_point.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;
import com.service.customer.loyalty_point.request.LoyaltyPointCreateRequest;
import com.service.customer.loyalty_point.service.LoyaltyPointService;
import com.service.customer.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class LoyaltyPointController {
    private final LoyaltyPointService loyaltyPointService;

    /** Lịch sử tích điểm + số dư hiện tại của khách hàng. */
    @GetMapping("/{id}/loyalty-points")
    public ResponseEntity<ApiResponse<Map<String, Object>>> findByCustomerId(@PathVariable("id") Long id) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("balance", loyaltyPointService.getBalance(id));
            body.put("history", loyaltyPointService.findByCustomerId(id));
            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                    .body(body)
                    .message("Lấy dữ liệu tích điểm thành công")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<Map<String, Object>>builder()
                            .message(e.getMessage())
                            .body(null)
                            .build());
        }
    }

    /** Điều chỉnh điểm thủ công (point âm để trừ điểm). */
    @PostMapping("/{id}/loyalty-points/adjust")
    public ResponseEntity<ApiResponse<LoyaltyPointEntity>> adjust(@PathVariable("id") Long id,
            @RequestBody LoyaltyPointCreateRequest request) {
        try {
            LoyaltyPointEntity entity = loyaltyPointService.adjust(id, request.getPoint(), request.getReason());
            return ResponseEntity.ok(ApiResponse.<LoyaltyPointEntity>builder()
                    .body(entity)
                    .message("Điều chỉnh điểm thành công")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<LoyaltyPointEntity>builder()
                            .message(e.getMessage())
                            .body(null)
                            .build());
        }
    }
}
