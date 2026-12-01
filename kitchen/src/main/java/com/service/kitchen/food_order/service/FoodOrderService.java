package com.service.kitchen.food_order.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailId;
import com.service.kitchen.food_order_detail.service.FoodOrderDetailService;
import com.service.kitchen.kafka.receive.Food;
import com.service.kitchen.kafka.receive.OrderConfirmedEvent;
import com.service.kitchen.kafka.receive.OrderMergedEvent;
import com.service.kitchen.kafka.send.FoodCompleteEvent;
import com.service.kitchen.kafka.send.FoodOrderCompleteEvent;
import com.service.kitchen.kafka.send.KitchenFoodSoldOutEvent;
import com.service.kitchen.kafka.service.ProducerService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FoodOrderService {
    private final FoodOrderRepository repository;
    private final FoodOrderDetailService foodOrderDetailService;
    private final FoodOrderAssembler foodOrderAssembler;
    private final ProducerService producerService;

    @Transactional
    public FoodOrderEntity create(OrderConfirmedEvent event) {
        // Idempotency: Kafka có thể giao lại message sau khi retry.
        FoodOrderEntity existing = repository.findByOrderId(event.getOrderId());
        if (existing != null) {
            log.warn("Đã tồn tại food order cho orderId={}, bỏ qua message trùng", event.getOrderId());
            return existing;
        }

        FoodOrderEntity entity = FoodOrderEntity.builder()
                .orderCreatedAt(event.getOrderCreatedAt())
                .orderId(event.getOrderId())
                .tableId(event.getTableId())
                .floorId(event.getFloorId())
                .restaurantId(event.getRestaurantId())
                .status(FoodOrderStatus.WAITING)
                .waitingCount(event.getFoods() == null ? 0 : event.getFoods().size())
                .build();
        FoodOrderEntity foodOrderEntity = repository.save(entity);

        foodOrderDetailService.createAll(event, entity.getId());

        return foodOrderEntity;
    }

    public Page<FoodOrderDto> findAllDto(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FoodOrderEntity> entityPage = repository.findAll(pageable);
        return entityPage.map(entity -> {
            List<FoodOrderDetailEntity> foodOrderDetailEntities = foodOrderDetailService
                    .findByIdFoodOrderId(entity.getId());
            return foodOrderAssembler.toDto(entity, foodOrderDetailEntities);
        });
    }

    /**
     * Cập nhật waitingCount bằng COUNT query (O(1) theo dữ liệu, không quét toàn bộ
     * detail trong bộ nhớ). Nếu không còn món WAITING thì hoàn thành đơn và phát
     * event kitchen.order.completed.
     */
    private void refreshOrderProgress(FoodOrderEntity order) {
        long waiting = foodOrderDetailService.countWaiting(order.getId());
        order.setWaitingCount((int) waiting);

        if (waiting == 0 && order.getStatus() == FoodOrderStatus.WAITING) {
            order.setStatus(FoodOrderStatus.COMPLETED);
            producerService.foodOrderCompleteEvent(
                    FoodOrderCompleteEvent.builder().orderId(order.getOrderId()).build());
        }
        repository.save(order);
    }

    public FoodOrderEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Bếp nấu xong 1 món. Kiểm tra orderId thuộc đúng food order để tránh cập nhật
     * nhầm đơn.
     */
    @Transactional
    public FoodOrderDetailEntity cookFood(Long foodOrderId, Long foodId, Long orderId) {
        FoodOrderEntity foodOrder = validateAndGetOrder(foodOrderId, orderId);

        FoodOrderDetailEntity entity = foodOrderDetailService.findByIdFoodOrderIdAndIdFoodId(foodOrderId,
                foodId);
        if (entity == null || !entity.getStatus().canTransitionTo(DetailStatus.COOKED)) {
            throw new RuntimeException("Không thể cập nhật trạng thái");
        }
        entity.setStatus(DetailStatus.COOKED);
        foodOrderDetailService.update(entity);

        refreshOrderProgress(foodOrder);

        producerService.foodCookedEvent(FoodCompleteEvent.builder()
                .foodId(foodId)
                .orderId(orderId)
                .status(entity.getStatus().toString())
                .build());

        return entity;
    }

    @Transactional
    public FoodOrderDetailEntity soldOutFood(Long foodOrderId, Long foodId, Long orderId) {
        FoodOrderEntity foodOrder = validateAndGetOrder(foodOrderId, orderId);

        FoodOrderDetailEntity entity = foodOrderDetailService.findByIdFoodOrderIdAndIdFoodId(foodOrderId,
                foodId);
        if (entity == null || !entity.getStatus().canTransitionTo(DetailStatus.SOLD_OUT)) {
            throw new RuntimeException("Không thể cập nhật trạng thái");
        }
        entity.setStatus(DetailStatus.SOLD_OUT);
        foodOrderDetailService.update(entity);

        refreshOrderProgress(foodOrder);

        producerService.foodSoldOutEvent(KitchenFoodSoldOutEvent.builder()
                .foodId(foodId)
                .foodName(entity.getFoodName())
                .orderId(orderId)
                .foodOrderId(foodOrderId)
                .quantity(entity.getQuantity())
                .price(entity.getPrice())
                .reason("Bếp báo hết món")
                .build());

        return entity;
    }

    private FoodOrderEntity validateAndGetOrder(Long foodOrderId, Long orderId) {
        FoodOrderEntity foodOrder = repository.findById(foodOrderId)
                .orElseThrow(() -> new RuntimeException("Food order không tồn tại"));
        if (orderId == null || !foodOrder.getOrderId().equals(orderId)) {
            throw new SecurityException("Order ID mismatch: " + orderId + " != " + foodOrder.getOrderId());
        }
        return foodOrder;
    }

    public List<FoodOrderDto> findByRestaurantId(Long id) {
        List<FoodOrderEntity> lEntities = repository.findByRestaurantId(id);
        return lEntities.stream()
                .map(entity -> {
                    List<FoodOrderDetailEntity> lDetailEntities = foodOrderDetailService
                            .findByIdFoodOrderId(entity.getId());
                    return foodOrderAssembler.toDto(entity, lDetailEntities);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void handleOrderDeleteEvent(Long orderId) {
        FoodOrderEntity entity = repository.findByOrderId(orderId);
        if (entity == null) {
            return;
        }
        List<FoodOrderDetailEntity> lDetailEntities = foodOrderDetailService.findByIdFoodOrderId(entity.getId());
        foodOrderDetailService.deleteAll(lDetailEntities);
        repository.delete(entity);
    }

    /** Đồng bộ khi Order Service gộp đơn: xoá đơn bị gộp, cập nhật lại đơn đích. */
    @Transactional
    public void handleOrderMergedEvent(OrderMergedEvent event) {
        if (event.getMergedOrderIds() != null) {
            for (Long mergedOrderId : event.getMergedOrderIds()) {
                if (mergedOrderId.equals(event.getOrderId())) {
                    continue;
                }
                FoodOrderEntity merged = repository.findByOrderId(mergedOrderId);
                if (merged != null) {
                    foodOrderDetailService.deleteAll(
                            foodOrderDetailService.findByIdFoodOrderId(merged.getId()));
                    repository.delete(merged);
                }
            }
        }

        FoodOrderEntity target = repository.findByOrderId(event.getOrderId());
        if (target == null) {
            target = FoodOrderEntity.builder()
                    .orderId(event.getOrderId())
                    .orderCreatedAt(event.getOrderCreatedAt())
                    .tableId(event.getTableId())
                    .floorId(event.getFloorId())
                    .restaurantId(event.getRestaurantId())
                    .status(FoodOrderStatus.WAITING)
                    .waitingCount(0)
                    .build();
            target = repository.save(target);
        }

        syncDetails(target, event.getFoods());
        refreshOrderProgress(target);
    }

    private void syncDetails(FoodOrderEntity order, List<Food> foods) {
        List<FoodOrderDetailEntity> existing = new ArrayList<>(
                foodOrderDetailService.findByIdFoodOrderId(order.getId()));
        Map<Long, FoodOrderDetailEntity> byFoodId = new HashMap<>();
        for (FoodOrderDetailEntity detail : existing) {
            byFoodId.put(detail.getId().getFoodId(), detail);
        }

        List<FoodOrderDetailEntity> toCreate = new ArrayList<>();
        if (foods != null) {
            for (Food food : foods) {
                FoodOrderDetailEntity detail = byFoodId.remove(food.getId());
                if (detail == null) {
                    toCreate.add(FoodOrderDetailEntity.builder()
                            .id(new FoodOrderDetailId(order.getId(), food.getId()))
                            .foodName(food.getFoodName())
                            .quantity(food.getQuantity())
                            .price(food.getCurrentPrice())
                            .status(DetailStatus.WAITING)
                            .build());
                } else {
                    detail.setFoodName(food.getFoodName());
                    detail.setQuantity(food.getQuantity());
                    detail.setPrice(food.getCurrentPrice());
                    foodOrderDetailService.update(detail);
                }
            }
        }

        if (!toCreate.isEmpty()) {
            toCreate.forEach(foodOrderDetailService::update);
        }
        if (!byFoodId.isEmpty()) {
            foodOrderDetailService.deleteAll(new ArrayList<>(byFoodId.values()));
        }
    }
}
