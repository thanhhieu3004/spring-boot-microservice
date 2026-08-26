package com.service.order.order_detail.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.repository.OrderDetailRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderDetailService {
    private final OrderDetailRepository repository;

    public List<OrderDetailEntity> createAll(List<OrderDetailEntity> list) {
        try {
            return repository.saveAll(list);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<OrderDetailEntity> findByOrderId(Long orderId) {
        return repository.findByIdOrderId(orderId);
    }

    public OrderDetailEntity findByIdOrderIdAndIdFoodId(Long orderId, Long foodId) {
        return repository.findByIdOrderIdAndIdFoodId(orderId, foodId);
    }

    public OrderDetailEntity update(OrderDetailEntity entity) {
        return repository.save(entity);
    }

    public void delete(OrderDetailEntity entity) {
        repository.delete(entity);
    }

    public int deleteByIdOrderId(Long orderId){
        return repository.deleteByIdOrderId(orderId);
    }

}
