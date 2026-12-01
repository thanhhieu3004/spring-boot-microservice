package com.service.menu.category.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.service.menu.category.entity.CategoryEntity;
import com.service.menu.category.repository.CategoryRepository;
import com.service.menu.category.request.CategoryCreateRequest;
import com.service.menu.category.request.CategoryUpdateRequest;
import com.service.menu.food.entity.FoodEntity;
import com.service.menu.food.repository.FoodRepository;
import com.service.menu.food.service.FoodService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final FoodRepository foodRepository;

    @Cacheable(value = "category_food", key = "'all'")
    public List<CategoryEntity> findAll() {
        return categoryRepository.findAll();
    }

    public CategoryEntity findById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @CacheEvict(value = "category_food", key = "'all'")
    public CategoryEntity create(CategoryCreateRequest request) {
        try {
            CategoryEntity category = new CategoryEntity();
            category.setName(request.getName());
            return categoryRepository.save(category);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @CacheEvict(value = "category_food", key = "'all'")
    public CategoryEntity update(Long id, CategoryUpdateRequest request) {
        CategoryEntity category = categoryRepository.findById(id).orElse(null);
        if (category != null) {
            category.setName(request.getName());
            return categoryRepository.save(category);
        }
        return null;
    }

    @CacheEvict(value = { "category_food", "foods" }, allEntries = true)
    @Transactional
    public void delete(Long id) {
        try {
            CategoryEntity category = categoryRepository.findById(id).orElse(null);
            if(category == null){
                return;
            }
            categoryRepository.delete(category);
            
            List<FoodEntity> lFoodEntities = foodRepository.findByCategoryId(id);
            if(lFoodEntities.size() == 0){
                return;
            }
            for(FoodEntity foodEntity : lFoodEntities){
                foodEntity.setCategoryId(null);
            }
            foodRepository.saveAll(lFoodEntities);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    
}
