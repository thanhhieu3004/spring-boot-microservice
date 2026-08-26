package com.service.menu.combo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.menu.combo.request.ComboCreateRequest;
import com.service.menu.combo.request.ComboUpdateRequest;
import com.service.menu.combo.response.ComboDto;
import com.service.menu.combo.service.ComboService;
import com.service.menu.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/combo")
@RequiredArgsConstructor
public class ComboController {
    private final ComboService comboService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComboDto>>> getCombosDto() {
        List<ComboDto> activeCombos = comboService.findAllDto();
        ApiResponse<List<ComboDto>> response = ApiResponse.<List<ComboDto>>builder()
                .message("Lấy danh sách combo thành công")
                .body(activeCombos)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ComboDto>> createCombo(@RequestBody ComboCreateRequest request) {
        try {
            ComboDto createdCombo = comboService.create(request);
            ApiResponse<ComboDto> response = ApiResponse.<ComboDto>builder()
                    .message("Tạo combo thành công")
                    .body(createdCombo)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<ComboDto> response = ApiResponse.<ComboDto>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{comboId}")
    public ResponseEntity<ApiResponse<Void>> deleteCombo(@PathVariable Long comboId) {
        try {
            comboService.delete(comboId);
            ApiResponse<Void> response = ApiResponse.<Void>builder()
                    .message("Xóa combo thành công")
                    .body(null)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<Void> response = ApiResponse.<Void>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping()
    public ResponseEntity<ApiResponse<ComboDto>> update(@RequestBody ComboUpdateRequest request) {
        try {
            ComboDto createdCombo = comboService.update(request);
            ApiResponse<ComboDto> response = ApiResponse.<ComboDto>builder()
                    .message("Sửa combo thành công")
                    .body(createdCombo)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<ComboDto> response = ApiResponse.<ComboDto>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }
}
