package com.service.order.order_detail.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.entity.OrderDetailId;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetailEntity, OrderDetailId> {
    List<OrderDetailEntity> findByIdOrderId(Long orderId);

    List<OrderDetailEntity> findByIdOrderIdIn(List<Long> orderIds);

    OrderDetailEntity findByIdOrderIdAndIdFoodId(Long orderId, Long foodId);

    int deleteByIdOrderId(Long orderId);
}
