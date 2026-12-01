package com.service.order.order.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.service.order.order.entity.OrderEntity;
import com.service.order.order.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByTableIdAndStatus(Long tableId, OrderStatus status);

    List<OrderEntity> findByTableIdAndStatusIn(Long tableId, Collection<OrderStatus> statuses);

    List<OrderEntity> findByIdIn(List<Long> orderIds);

    List<OrderEntity> findByCustomerPhone(String phone);

    List<OrderEntity> findByTableId(Long tableId);
}
