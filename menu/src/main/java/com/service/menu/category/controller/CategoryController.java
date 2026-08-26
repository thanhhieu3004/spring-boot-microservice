package com.service.menu.category.controller;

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

import com.service.menu.category.entity.CategoryEntity;
import com.service.menu.category.request.CategoryCreateRequest;
import com.service.menu.category.request.CategoryUpdateRequest;
import com.service.menu.category.service.CategoryService;
import com.service.menu.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryEntity>> create(@RequestBody CategoryCreateRequest request) {
        try {
            CategoryEntity createdCategory = categoryService.create(request);
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message("Tạo danh mục thành công")
                    .body(createdCategory)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long categoryId) {
        try {
            categoryService.delete(categoryId);
            ApiResponse<Void> response = ApiResponse.<Void>builder()
                    .message("Xóa danh mục thành công")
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

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryEntity>> findById(@PathVariable Long id) {
        try {
            CategoryEntity category = categoryService.findById(id);
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message("Lấy danh mục thành công")
                    .body(category)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryEntity>>> findAll() {
        List<CategoryEntity> activeCategories = categoryService.findAll();
        ApiResponse<List<CategoryEntity>> response = ApiResponse.<List<CategoryEntity>>builder()
                .message("Lấy danh sách danh mục thành công")
                .body(activeCategories)
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryEntity>> update(@RequestBody CategoryUpdateRequest request,
                                                                @PathVariable Long id) {
        try {
            CategoryEntity createdCategory = categoryService.update(id, request);
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message("Sửa danh mục thành công")
                    .body(createdCategory)
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponse<CategoryEntity> response = ApiResponse.<CategoryEntity>builder()
                    .message(e.getMessage())
                    .body(null)
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }
}
