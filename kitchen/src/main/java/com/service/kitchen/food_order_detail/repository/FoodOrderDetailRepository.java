package com.service.kitchen.food_order_detail.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.kitchen.food_order_detail.entity.DetailStatus;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailId;

@Repository
public interface FoodOrderDetailRepository extends JpaRepository<FoodOrderDetailEntity, FoodOrderDetailId> {
    List<FoodOrderDetailEntity> findByIdFoodOrderId(Long id);

    FoodOrderDetailEntity findByIdFoodOrderIdAndIdFoodId(Long foodOrderId, Long foodId);

    long countByIdFoodOrderIdAndStatus(Long foodOrderId, DetailStatus status);
}
