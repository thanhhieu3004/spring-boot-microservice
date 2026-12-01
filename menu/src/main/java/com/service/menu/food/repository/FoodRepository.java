package com.service.menu.food.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.menu.food.entity.FoodEntity;

@Repository
public interface FoodRepository extends JpaRepository<FoodEntity, Long> {
    List<FoodEntity> findByStatus(String status);

    List<FoodEntity> findByCategoryId(Long id);

    List<FoodEntity> findByCategoryIdAndStatus(Long categoryId, String status);
}
