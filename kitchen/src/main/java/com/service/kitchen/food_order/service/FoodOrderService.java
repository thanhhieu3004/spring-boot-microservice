package com.service.kitchen.food_order.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.service.kitchen.food_order.assembler.FoodOrderAssembler;
import com.service.kitchen.food_order.entity.FoodOrderEntity;
import com.service.kitchen.food_order.entity.FoodOrderStatus;
import com.service.kitchen.food_order.repository.FoodOrderRepository;
import com.service.kitchen.food_order.repsonse.dto.FoodOrderDto;
import com.service.kitchen.food_order_detail.entity.DetailStatus;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.food_order_detail.service.FoodOrderDetailService;
import com.service.kitchen.kafka.receive.OrderConfirmedEvent;
import com.service.kitchen.kafka.send.FoodCompleteEvent;
import com.service.kitchen.kafka.send.FoodOrderCompleteEvent;
import com.service.kitchen.kafka.service.ProducerService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodOrderService {
    private final FoodOrderRepository repository;
    private final FoodOrderDetailService foodOrderDetailService;
    private final FoodOrderAssembler foodOrderAssembler;
    private final ProducerService producerService;

    @Transactional
    public FoodOrderEntity create(OrderConfirmedEvent event){
        FoodOrderEntity entity = FoodOrderEntity.builder()
                                                .orderCreatedAt(event.getOrderCreatedAt())
                                                .orderId(event.getOrderId())
                                                .tableId(event.getTableId())
                                                .floorId(event.getFloorId())
                                                .restaurantId(event.getRestaurantId())
                                                .status(FoodOrderStatus.WAITING)
                                                .build();
        FoodOrderEntity foodOrderEntity = repository.save(entity);

        foodOrderDetailService.createAll(event, entity.getId());

        return foodOrderEntity;

    }

    public Page<FoodOrderDto> findAllDto(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        Page<FoodOrderEntity> entityPage = repository.findAll(pageable);
        Page<FoodOrderDto> dtoPage = entityPage.map(entity -> {
            List<FoodOrderDetailEntity> foodOrderDetailEntities = 
                            foodOrderDetailService.findByIdFoodOrderId(entity.getId());
            return foodOrderAssembler.toDto(entity, foodOrderDetailEntities);
        });
        return dtoPage;
    }

    // method kiểm tra nếu là món cuối trong đơn thì cập nhật status của đơn
    public void completeFoodOrder(Long id){
        List<FoodOrderDetailEntity> list = foodOrderDetailService.findByIdFoodOrderId(id);
        boolean check = true;
        for(FoodOrderDetailEntity entity2 : list){
            if(entity2.getStatus().equals(DetailStatus.WAITING)){
                check = false;
            }
        }
        if(check){
            FoodOrderEntity entity = repository.findById(id).orElse(null);
            entity.setStatus(FoodOrderStatus.COMPLETED);
            repository.save(entity);

            FoodOrderCompleteEvent event = FoodOrderCompleteEvent.builder().orderId(entity.getOrderId()).build();
            producerService.foodOrderCompleteEvent(event);
        }
        
    }

    public FoodOrderEntity findById(Long id){
        return repository.findById(id).orElse(null);
    }


    // trường hợp bếp nấu 2/3 1 món (quantity) thì nhân viên vào order service sửa trực tiếp
    public FoodOrderDetailEntity cookFood(Long foodOrderId, Long foodId, Long orderId){
        FoodOrderDetailEntity entity = foodOrderDetailService.findByIdFoodOrderIdAndIdFoodId(foodOrderId, foodId);
        if(entity == null || !entity.getStatus().canTransitionTo(DetailStatus.COOKED)){
            throw new RuntimeException("Không thể cập nhật trạng thái");
        }
        entity.setStatus(DetailStatus.COOKED);
        foodOrderDetailService.update(entity);

        // kiểm tra nếu là tất cả các món đều cooked thì cập nhật food-order
        completeFoodOrder(foodOrderId);

        FoodCompleteEvent event = FoodCompleteEvent.builder()
                                    .foodId(foodId)
                                    .orderId(orderId)
                                    .status(entity.getStatus().toString())
                                    .build();
        producerService.foodCompleteEvent(event);

        return entity;
    }

    public FoodOrderDetailEntity soldOutFood(Long foodOrderId, Long foodId, Long orderId){
        FoodOrderDetailEntity entity = foodOrderDetailService.findByIdFoodOrderIdAndIdFoodId(foodOrderId, foodId);
        if(entity == null || !entity.getStatus().canTransitionTo(DetailStatus.SOLD_OUT)){
            throw new RuntimeException("Không thể cập nhật trạng thái");
        }
        entity.setStatus(DetailStatus.SOLD_OUT);
        foodOrderDetailService.update(entity);

        completeFoodOrder(foodOrderId);

        FoodCompleteEvent event = FoodCompleteEvent.builder()
                                    .foodId(foodId)
                                    .orderId(orderId)
                                    .status(entity.getStatus().toString())
                                    .build();
        producerService.foodCompleteEvent(event);
        return entity;
    }


    public List<FoodOrderDto> findByRestaurantId(Long id){
        List<FoodOrderEntity> lEntities = repository.findByRestaurantId(id);
        List<FoodOrderDto> lFoodOrderDtos = lEntities.stream()
                                .map(entity -> {
                                    List<FoodOrderDetailEntity> lDetailEntities = foodOrderDetailService.findByIdFoodOrderId(entity.getId());
                                    return foodOrderAssembler.toDto(entity, lDetailEntities);
                                })
                                .collect(Collectors.toList());
        return  lFoodOrderDtos;
    }

    public void handleOrderDeleteEvent(Long orderId){
        FoodOrderEntity entity = repository.findByOrderId(orderId);
        List<FoodOrderDetailEntity> lDetailEntities = foodOrderDetailService.findByIdFoodOrderId(entity.getId());

        foodOrderDetailService.deleteAll(lDetailEntities);
        repository.delete(entity);
    }
}
