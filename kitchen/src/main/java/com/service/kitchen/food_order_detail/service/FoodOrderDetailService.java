package com.service.kitchen.food_order_detail.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.service.kitchen.food_order.entity.FoodOrderEntity;
import com.service.kitchen.food_order.service.FoodOrderService;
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

    public List<FoodOrderDetailEntity> create(){
        return null;
    }

    public void createAll(OrderConfirmedEvent event, Long foodOrderId){
        List<FoodOrderDetailEntity> foodOrderDetailEntities = new ArrayList<>();
        for(Food food : event.getFoods()){
            FoodOrderDetailId foodOrderDetailId = new FoodOrderDetailId(foodOrderId, food.getId());
            foodOrderDetailEntities.add(
                FoodOrderDetailEntity.builder().status(DetailStatus.WAITING)
                                    .id(foodOrderDetailId)
                                    .foodName(food.getFoodName())
                                    .quantity(food.getQuantity())
                                    .price(food.getCurrentPrice())
                                    .build()
            );
        }

        repository.saveAll(foodOrderDetailEntities);
    }

    public List<FoodOrderDetailEntity> findByIdFoodOrderId(Long foodOrderId){
        return repository.findByIdFoodOrderId(foodOrderId);
    }

    public FoodOrderDetailEntity findByIdFoodOrderIdAndIdFoodId(Long foodOrderId, Long foodId){
        return repository.findByIdFoodOrderIdAndIdFoodId(foodOrderId, foodId);
    }

    public FoodOrderDetailEntity update(FoodOrderDetailEntity entity){
        return repository.save(entity);
    }
    
    public void deleteAll(List<FoodOrderDetailEntity> lDetailEntities){
        repository.deleteAll(lDetailEntities);
    }

    

    
}
