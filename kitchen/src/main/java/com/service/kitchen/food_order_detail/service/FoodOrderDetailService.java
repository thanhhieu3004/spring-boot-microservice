package com.service.kitchen.food_order_detail.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.service.kitchen.food_order_detail.entity.DetailStatus;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailId;
import com.service.kitchen.food_order_detail.repository.FoodOrderDetailRepository;
import com.service.kitchen.kafka.receive.Food;
import com.service.kitchen.kafka.receive.OrderConfirmedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodOrderDetailService {
    private final FoodOrderDetailRepository repository;

    public List<FoodOrderDetailEntity> create() {
        return null;
    }

    public List<FoodOrderDetailEntity> createAll(OrderConfirmedEvent event, Long foodOrderId) {
        return createAll(event.getFoods(), foodOrderId);
    }

    public List<FoodOrderDetailEntity> createAll(List<Food> foods, Long foodOrderId) {
        List<FoodOrderDetailEntity> foodOrderDetailEntities = new ArrayList<>();
        for (Food food : foods) {
            FoodOrderDetailId foodOrderDetailId = new FoodOrderDetailId(foodOrderId, food.getId());
            foodOrderDetailEntities.add(
                    FoodOrderDetailEntity.builder().status(DetailStatus.WAITING)
                            .id(foodOrderDetailId)
                            .foodName(food.getFoodName())
                            .quantity(food.getQuantity())
                            .price(food.getCurrentPrice())
                            .build());
        }
        return repository.saveAll(foodOrderDetailEntities);
    }

    public List<FoodOrderDetailEntity> findByIdFoodOrderId(Long foodOrderId) {
        return repository.findByIdFoodOrderId(foodOrderId);
    }

    public FoodOrderDetailEntity findByIdFoodOrderIdAndIdFoodId(Long foodOrderId, Long foodId) {
        return repository.findByIdFoodOrderIdAndIdFoodId(foodOrderId, foodId);
    }

    public long countWaiting(Long foodOrderId) {
        return repository.countByIdFoodOrderIdAndStatus(foodOrderId, DetailStatus.WAITING);
    }

    public FoodOrderDetailEntity update(FoodOrderDetailEntity entity) {
        return repository.save(entity);
    }

    public void deleteAll(List<FoodOrderDetailEntity> lDetailEntities) {
        repository.deleteAll(lDetailEntities);
    }
}
