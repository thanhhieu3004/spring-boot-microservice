package com.service.order.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.order.order.entity.OrderEntity;
import com.service.order.order.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<OrderEntity, Long>{
    public List<OrderEntity> findByTableIdAndStatus(Long tableId, OrderStatus status);

    public List<OrderEntity> findByIdIn(List<Long> orderIds);

    public List<OrderEntity> findByCustomerPhone(String phone);

    public List<OrderEntity> findByTableId(Long tableId);
}
