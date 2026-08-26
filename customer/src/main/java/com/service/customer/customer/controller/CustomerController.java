package com.service.customer.customer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.request.CustomerCreateRequest;
import com.service.customer.customer.request.CustomerUpdateRequest;
import com.service.customer.customer.service.CustomerService;
import com.service.customer.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerEntity>> create(@RequestBody CustomerCreateRequest request){
        try {
            CustomerEntity entity = customerService.create(request);
            return ResponseEntity.ok(ApiResponse.<CustomerEntity>builder()
                                                .body(entity)
                                                .message("Tạo khách hàng thành công")
                                                .build()                                  
            );                                    
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<CustomerEntity>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
        
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> findById(@PathVariable Long id){
        try {
            return ResponseEntity.ok(ApiResponse.<CustomerEntity>builder()
                                            .body(customerService.findById(id))
                                            .message("Lấy khách hàng thành công")
                                            .build()    
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<CustomerEntity>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<List<CustomerEntity>>> findAll(){
        try {
            return ResponseEntity.ok(ApiResponse.<List<CustomerEntity>>builder()
                                            .body(customerService.findAll())
                                            .message("Lấy khách hàng thành công")
                                            .build()    
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<List<CustomerEntity>>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
    }

    @PostMapping("/block/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> block(@PathVariable Long id){
        try {
            return ResponseEntity.ok(ApiResponse.<CustomerEntity>builder()
                                            .body(customerService.block(id))
                                            .message("Khóa khách hàng thành công")
                                            .build()    
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<CustomerEntity>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
    }

    @PostMapping("/unblock/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> unblock(@PathVariable Long id){
        try {
            return ResponseEntity.ok(ApiResponse.<CustomerEntity>builder()
                                            .body(customerService.unblock(id))
                                            .message("Mở khóa khách hàng thành công")
                                            .build()    
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<CustomerEntity>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerEntity>> update(@PathVariable Long id, @RequestBody CustomerUpdateRequest request){
        try {
            return ResponseEntity.ok(ApiResponse.<CustomerEntity>builder()
                                            .body(customerService.update(id, request))
                                            .message("Cập nhật khách hàng thành công")
                                            .build()    
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.<CustomerEntity>builder()
                                                                .message(e.getMessage())
                                                                .body(null)
                                                                .build()
                                );
        }
    }
}
