package com.service.menu.food.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.service.menu.food.entity.FoodEntity;
import com.service.menu.food.repository.FoodRepository;
import com.service.menu.food.request.FoodCreateRequest;
import com.service.menu.food.request.FoodUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodService {
    private static final String ACTIVE = "ACTIVE";

    private final FoodRepository foodRepository;

    @CacheEvict(value = "foods", allEntries = true)
    public FoodEntity deleteFood(Long foodId) {
        FoodEntity foodEntity = foodRepository.findById(foodId)
                .orElse(null);
        if (foodEntity == null) {
            throw new RuntimeException("Không tìm thấy món ăn với ID: " + foodId);
        }
        foodEntity.setStatus("INACTIVE");
        return foodRepository.save(foodEntity);
    }

    @Caching(evict = {
            @CacheEvict(value = "foods", key = "'category:' + #request.categoryId"),
            @CacheEvict(value = "foods", key = "'all:active'")
    })
    public FoodEntity create(FoodCreateRequest request) {
        FoodEntity foodEntity = new FoodEntity();
        foodEntity.setName(request.getName());
        foodEntity.setPrice(request.getPrice());
        foodEntity.setUrl(request.getUrl());
        foodEntity.setStatus(ACTIVE);
        foodEntity.setCategoryId(request.getCategoryId());
        return foodRepository.save(foodEntity);
    }

    @CacheEvict(value = "foods", allEntries = true)
    public FoodEntity update(Long foodId, FoodUpdateRequest request) {
        FoodEntity foodEntity = foodRepository.findById(foodId)
                .orElse(null);
        if (foodEntity == null) {
            throw new RuntimeException("Không tìm thấy món ăn với ID: " + foodId);
        }
        foodEntity.setPrice(request.getPrice());
        foodEntity.setUrl(request.getUrl());
        foodEntity.setCategoryId(request.getCategoryId());
        return foodRepository.save(foodEntity);
    }

    /** Danh sách món đang bán (ACTIVE) - có cache. */
    @Cacheable(value = "foods", key = "'all:active'", unless = "#result == null")
    public List<FoodEntity> findAll() {
        return foodRepository.findByStatus(ACTIVE);
    }

    /** Dành cho admin: bao gồm cả món INACTIVE/SOLD_OUT. */
    public List<FoodEntity> findAllIncludingInactive() {
        return foodRepository.findAll();
    }

    public List<FoodEntity> findAllWithoutRedis() {
        return foodRepository.findByStatus(ACTIVE);
    }

    public FoodEntity findById(Long foodId) {
        return foodRepository.findById(foodId)
                .orElse(null);
    }

    @Cacheable(value = "foods", key = "'category:' + #categoryId", unless = "#result == null")
    public List<FoodEntity> findByCategoryId(Long categoryId) {
        return foodRepository.findByCategoryIdAndStatus(categoryId, ACTIVE);
    }

    @CacheEvict(value = "foods", allEntries = true)
    public void active(Long id) {
        FoodEntity foodEntity = foodRepository.findById(id).orElse(null);
        if (foodEntity == null) {
            return;
        }
        foodEntity.setStatus(ACTIVE);
        foodRepository.save(foodEntity);
    }

    /** Bếp báo hết món: ẩn món khỏi thực đơn đang bán và xoá cache. */
    @CacheEvict(value = "foods", allEntries = true)
    public void markSoldOut(Long foodId) {
        if (foodId == null) {
            return;
        }
        FoodEntity foodEntity = foodRepository.findById(foodId).orElse(null);
        if (foodEntity == null) {
            return;
        }
        foodEntity.setStatus("SOLD_OUT");
        foodRepository.save(foodEntity);
    }
}
