package com.service.payment.transaction.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.payment.repsonse.ApiResponse;
import com.service.payment.transaction.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;
    
    @GetMapping
    public ResponseEntity<?> findAll(){
        ApiResponse<?> apiResponse = ApiResponse.builder()
                                        .body(transactionService.findAll())
                                        .message("Lấy danh sách giao dịch thành công")
                                        .build();
        return ResponseEntity.ok(apiResponse);
    }
}
