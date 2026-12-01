package com.service.order.kafka.service;

import java.util.List;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.service.order.kafka.event.receive.FoodCompleteEvent;
import com.service.order.kafka.event.receive.FoodOrderCompleteEvent;
import com.service.order.kafka.event.receive.KitchenFoodSoldOutEvent;
import com.service.order.kafka.event.receive.PaymentSuccessEvent;
import com.service.order.order.entity.OrderEntity;
import com.service.order.order.entity.OrderStatus;
import com.service.order.order.service.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Consumer có kiểu dữ liệu. Lỗi xử lý sẽ được retry 3 lần rồi đẩy vào topic DLQ
 * tương ứng (kitchen.food.cooked.dlq, ...).
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ConsumerService {
    private final OrderService orderService;

    /** Bếp nấu xong 1 món (tên cũ: kitchen.food.complete). */
    @KafkaListener(topics = "kitchen.food.cooked", groupId = "order-service-group", containerFactory = "foodCookedListenerFactory")
    public void consumeFoodCooked(@Payload FoodCompleteEvent event) {
        log.info("Nhận kitchen.food.cooked orderId={} foodId={}", event.getOrderId(), event.getFoodId());
        orderService.handleFoodCooked(event);
    }

    /** Bếp hoàn thành toàn bộ đơn (tên cũ: kitchen.foodOrder.complete). */
    @KafkaListener(topics = "kitchen.order.completed", groupId = "order-service-group", containerFactory = "foodOrderCompletedListenerFactory")
    public void consumeFoodOrderCompleted(@Payload FoodOrderCompleteEvent event) {
        log.info("Nhận kitchen.order.completed orderId={}", event.getOrderId());
        orderService.handleOrderCompletedFromKitchen(event.getOrderId());
    }

    /** Bếp báo hết món: cập nhật SOLD_OUT + hoàn tiền món nếu đã thanh toán. */
    @KafkaListener(topics = "kitchen.food.sold_out", groupId = "order-service-group", containerFactory = "foodSoldOutListenerFactory")
    public void consumeFoodSoldOut(@Payload KitchenFoodSoldOutEvent event) {
        log.info("Nhận kitchen.food.sold_out orderId={} foodId={}", event.getOrderId(), event.getFoodId());
        orderService.handleFoodSoldOut(event);
    }

    @KafkaListener(topics = "payment.success", groupId = "order-service-group", containerFactory = "paymentSuccessListenerFactory")
    public void consumePaymentSuccess(@Payload PaymentSuccessEvent event) {
        List<OrderEntity> list = orderService.findByIdIn(event.getOrderIds());
        for (OrderEntity entity : list) {
            entity.setStatus(OrderStatus.COMPLETED);
        }
        orderService.setPaidOrders(list);
        log.info("Đã hoàn thành {} đơn sau khi thanh toán", list.size());
    }
}
