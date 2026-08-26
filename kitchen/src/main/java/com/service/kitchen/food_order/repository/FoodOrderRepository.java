package com.service.kitchen.food_order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.kitchen.food_order.entity.FoodOrderEntity;

@Repository
public interface FoodOrderRepository extends JpaRepository<FoodOrderEntity, Long> {
    public List<FoodOrderEntity> findByRestaurantId(Long restaurantId);
    public FoodOrderEntity findByOrderId(Long orderId);
}
