package com.service.menu.food.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.service.menu.food.entity.FoodEntity;
import com.service.menu.food.repository.FoodRepository;
import com.service.menu.food.request.FoodCreateRequest;
import com.service.menu.food.request.FoodUpdateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodService {
    private final FoodRepository foodRepository;

    @CacheEvict(value = "food", allEntries = true)
    public FoodEntity deleteFood(Long foodId) {
        FoodEntity foodEntity = foodRepository.findById(foodId)
                .orElse(null);
        if (foodEntity == null) {
            throw new RuntimeException("Không tìm thấy món ăn với ID: " + foodId);
        }
        foodEntity.setStatus("INACTIVE");
        return foodRepository.save(foodEntity);
    }
    
    @CacheEvict(value = "food", allEntries = true)
    public FoodEntity create(FoodCreateRequest request) {
        FoodEntity foodEntity = new FoodEntity();
        foodEntity.setName(request.getName());
        foodEntity.setPrice(request.getPrice());
        foodEntity.setUrl(request.getUrl());
        foodEntity.setStatus("ACTIVE");
        foodEntity.setCategoryId(request.getCategoryId());
        return foodRepository.save(foodEntity);
    }

    @CacheEvict(value = "food", allEntries = true)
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

    @Cacheable(value = "food", key = "'all'")
    public List<FoodEntity> findAll() {
        return foodRepository.findAll();
    }

    public List<FoodEntity> findAllWithoutRedis(){
        return foodRepository.findAll();
    }
    
    public FoodEntity findById(Long foodId) {
        return foodRepository.findById(foodId)
                .orElse(null);
    }

    public List<FoodEntity> findByCategoryId(Long categoryId){
        return foodRepository.findByCategoryId(categoryId);
    }

    @CacheEvict(value = "food", allEntries = true)
    public void active(Long id){
        FoodEntity foodEntity = foodRepository.findById(id).orElse(null);
        if(foodEntity == null){
            return;
        }
        foodEntity.setStatus("ACTIVE");
        foodRepository.save(foodEntity);
    }

}
