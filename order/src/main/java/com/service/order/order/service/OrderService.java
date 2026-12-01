package com.service.order.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.service.order.kafka.event.receive.KitchenFoodSoldOutEvent;
import com.service.order.kafka.event.send.OrderConfirmedEvent;
import com.service.order.kafka.event.send.OrderDeleteEvent;
import com.service.order.kafka.event.send.OrderMergedEvent;
import com.service.order.kafka.service.ProducerService;
import com.service.order.order.assembler.OrderAssembler;
import com.service.order.order.entity.OrderEntity;
import com.service.order.order.entity.OrderStatus;
import com.service.order.order.repository.OrderRepository;
import com.service.order.order.request.Food;
import com.service.order.order.request.OrderCreateRequest;
import com.service.order.order.request.OrderUpdateRequest;
import com.service.order.order.response.dto.OrderDto;
import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.entity.OrderDetailId;
import com.service.order.order_detail.entity.OrderDetailStatus;
import com.service.order.order_detail.repository.OrderDetailRepository;
import com.service.order.payment.client.PaymentRefundClient;
import com.service.order.payment.client.dto.PartialRefundRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProducerService producerService;
    private final OrderAssembler orderAssembler;
    private final PaymentRefundClient paymentRefundClient;

    @Transactional
    public OrderDto create(OrderCreateRequest request) {
        try {
            OrderEntity entity = OrderEntity.builder()
                    .customerPhone(request.getCustomerPhone())
                    .customerName(request.getCustomerName())
                    .totalPrice(request.getTotalPrice())
                    .status(OrderStatus.WAIT_CONFIRM)
                    .restaurantId(request.getRestaurantId())
                    .floorId(request.getFloorId())
                    .tableId(request.getTableId())
                    .build();

            OrderEntity newEntity = orderRepository.save(entity);

            List<OrderDetailEntity> list = new ArrayList<>();
            for (Food food : request.getFoods()) {
                OrderDetailId orderDetailId = new OrderDetailId(newEntity.getId(), food.getId());
                OrderDetailEntity entity2 = OrderDetailEntity.builder()
                        .currentPrice(food.getCurrentPrice())
                        .quantity(food.getQuantity())
                        .id(orderDetailId)
                        .status(OrderDetailStatus.WAIT_CONFIRM)
                        .foodName(food.getFoodName())
                        .build();
                list.add(entity2);
            }
            List<OrderDetailEntity> newLDetailEntities = orderDetailRepository.saveAll(list);

            return orderAssembler.toDto(newEntity, newLDetailEntities);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<OrderEntity> findAll() {
        return orderRepository.findAll();
    }

    @Transactional
    public void delete(Long id) {
        OrderEntity entity = findById(id);
        if (entity == null)
            return;
        orderDetailRepository.deleteByIdOrderId(id);
        orderRepository.delete(entity);

        producerService.sendOrderDeletedEvent(OrderDeleteEvent.builder().orderId(id).build());
    }

    public void completeOrder(Long id) {
        OrderEntity entity = findById(id);
        if (entity != null && entity.getStatus().canTransitionTo(OrderStatus.COMPLETED)) {
            entity.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(entity);
        } else {
            throw new RuntimeException("Không thể hoàn thành đơn hàng");
        }
    }

    public OrderEntity findById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public OrderDto findByIdDto(Long id) {
        OrderEntity entity = findById(id);
        if (entity != null) {
            List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(entity.getId());
            return orderAssembler.toDto(entity, lDetailEntities);
        }
        return null;
    }

    public List<OrderDto> findAllDto() {
        return toDtos(orderRepository.findAll());
    }

    /**
     * Diff logic: chỉ update/insert/delete phần chênh lệch thay vì xoá sạch rồi tạo
     * lại (giữ nguyên trạng thái/created-at của detail không thay đổi).
     */
    @Transactional
    public OrderDto update(OrderUpdateRequest request) {
        OrderEntity entity = orderRepository.findById(request.getId()).orElse(null);
        if (entity == null)
            return null;

        if (!OrderStatus.WAIT_CONFIRM.toString().equals(request.getStatus())) {
            throw new RuntimeException("Không thể cập nhật đơn món");
        }

        entity.setCustomerName(request.getCustomerName());
        entity.setCustomerPhone(request.getCustomerPhone());
        entity.setTableId(request.getTableId());
        entity.setTotalPrice(request.getTotalPrice());
        orderRepository.save(entity);

        List<OrderDetailEntity> existing = orderDetailRepository.findByIdOrderId(request.getId());
        Map<Long, OrderDetailEntity> existingByFood = new HashMap<>();
        for (OrderDetailEntity detail : existing) {
            existingByFood.put(detail.getId().getFoodId(), detail);
        }

        Set<Long> requestedFoodIds = new HashSet<>();
        List<OrderDetailEntity> toSave = new ArrayList<>();
        if (request.getFoods() != null) {
            for (Food food : request.getFoods()) {
                if (food.getId() == null) {
                    continue;
                }
                requestedFoodIds.add(food.getId());
                OrderDetailEntity detail = existingByFood.get(food.getId());
                if (detail == null) {
                    detail = OrderDetailEntity.builder()
                            .id(new OrderDetailId(entity.getId(), food.getId()))
                            .currentPrice(food.getCurrentPrice())
                            .quantity(food.getQuantity())
                            .foodName(food.getFoodName())
                            .status(OrderDetailStatus.WAIT_CONFIRM)
                            .build();
                } else {
                    detail.setCurrentPrice(food.getCurrentPrice());
                    detail.setQuantity(food.getQuantity());
                    detail.setFoodName(food.getFoodName());
                }
                toSave.add(detail);
            }
        }

        List<OrderDetailEntity> toDelete = existing.stream()
                .filter(detail -> !requestedFoodIds.contains(detail.getId().getFoodId()))
                .collect(Collectors.toList());
        if (!toDelete.isEmpty()) {
            orderDetailRepository.deleteAll(toDelete);
        }

        List<OrderDetailEntity> saved = orderDetailRepository.saveAll(toSave);
        return orderAssembler.toDto(entity, saved);
    }

    public OrderEntity save(OrderEntity entity) {
        return orderRepository.save(entity);
    }

    /** Batch-load detail cho nhiều order -> tránh N+1 query. */
    private List<OrderDto> toDtos(List<OrderEntity> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> orderIds = orders.stream().map(OrderEntity::getId).toList();
        List<OrderDetailEntity> details = orderDetailRepository.findByIdOrderIdIn(orderIds);
        Map<Long, List<OrderDetailEntity>> detailsByOrder = new HashMap<>();
        for (OrderDetailEntity detail : details) {
            detailsByOrder.computeIfAbsent(detail.getId().getOrderId(), key -> new ArrayList<>()).add(detail);
        }
        return orders.stream()
                .map(order -> orderAssembler.toDto(order,
                        detailsByOrder.getOrDefault(order.getId(), new ArrayList<>())))
                .collect(Collectors.toList());
    }

    public List<OrderDto> findByTableIdAndStatus(Long tableId, OrderStatus status) {
        return toDtos(orderRepository.findByTableIdAndStatus(tableId, status));
    }

    public void setPaidOrders(List<OrderEntity> list) {
        orderRepository.saveAll(list);
    }

    public List<OrderEntity> findByIdIn(List<Long> ids) {
        return orderRepository.findByIdIn(ids);
    }

    @Transactional
    public void confirm(Long orderId) {
        try {
            OrderEntity entity = findById(orderId);
            if (entity != null) {
                entity.setStatus(OrderStatus.COOKING);
                entity = orderRepository.save(entity);
                List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(orderId);
                for (OrderDetailEntity entity2 : lDetailEntities) {
                    entity2.setStatus(OrderDetailStatus.COOKING);
                }
                lDetailEntities = orderDetailRepository.saveAll(lDetailEntities);

                List<Food> foods = lDetailEntities.stream()
                        .map(detail -> Food.builder()
                                .currentPrice(detail.getCurrentPrice())
                                .quantity(detail.getQuantity())
                                .foodName(detail.getFoodName())
                                .id(detail.getId().getFoodId())
                                .build())
                        .collect(Collectors.toList());

                OrderConfirmedEvent event = OrderConfirmedEvent.builder()
                        .floorId(entity.getFloorId())
                        .restaurantId(entity.getRestaurantId())
                        .tableId(entity.getTableId())
                        .orderCreatedAt(entity.getCreatedAt())
                        .orderId(entity.getId())
                        .foods(foods)
                        .build();

                producerService.sendOrderConfirmedEvent(event);
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<OrderDto> findByCustomerPhone(String phone) {
        List<OrderEntity> lEntities = orderRepository.findByCustomerPhone(phone);
        if (lEntities.size() == 0) {
            return null;
        }
        return toDtos(lEntities);
    }

    /** 3 query riêng lẻ -> 1 query duy nhất. */
    public List<OrderDto> findByCustomerTable(Long tableId) {
        List<OrderEntity> lOrderEntities = orderRepository.findByTableIdAndStatusIn(tableId,
                List.of(OrderStatus.WAIT_CONFIRM, OrderStatus.COOKING, OrderStatus.COOKED));
        return toDtos(lOrderEntities);
    }

    public List<OrderDto> findByTableOrder(Long tableId) {
        return toDtos(orderRepository.findByTableIdAndStatusIn(tableId,
                List.of(OrderStatus.WAIT_CONFIRM, OrderStatus.COOKING, OrderStatus.COOKED)));
    }

    // ------------------------------------------------------------------
    // Merge order
    // ------------------------------------------------------------------

    @Transactional
    public OrderDto merge(Long tableId, List<Long> orderIds) {
        if (orderIds == null || orderIds.size() < 2) {
            throw new RuntimeException("Cần ít nhất 2 đơn hàng để gộp");
        }

        List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(orderIds));
        List<OrderEntity> orders = orderRepository.findByIdIn(distinctIds);
        if (orders.size() != distinctIds.size()) {
            throw new RuntimeException("Một số đơn hàng không tồn tại");
        }

        for (OrderEntity order : orders) {
            if (!order.getTableId().equals(tableId)) {
                throw new RuntimeException("Tất cả đơn hàng phải cùng một bàn");
            }
            if (order.getStatus() == OrderStatus.COMPLETED) {
                throw new RuntimeException("Không thể gộp đơn đã hoàn thành");
            }
        }

        Long targetId = distinctIds.get(0);
        OrderEntity target = orders.stream()
                .filter(order -> order.getId().equals(targetId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đích"));

        List<OrderDetailEntity> allDetails = orderDetailRepository.findByIdOrderIdIn(distinctIds);
        Map<Long, List<OrderDetailEntity>> detailsByOrder = new HashMap<>();
        for (OrderDetailEntity detail : allDetails) {
            detailsByOrder.computeIfAbsent(detail.getId().getOrderId(), key -> new ArrayList<>()).add(detail);
        }

        Map<Long, OrderDetailEntity> targetByFood = new HashMap<>();
        for (OrderDetailEntity detail : detailsByOrder.getOrDefault(targetId, new ArrayList<>())) {
            targetByFood.put(detail.getId().getFoodId(), detail);
        }

        List<OrderDetailEntity> toSave = new ArrayList<>();
        List<OrderDetailEntity> toDelete = new ArrayList<>();

        for (Long orderId : distinctIds) {
            if (orderId.equals(targetId)) {
                continue;
            }
            for (OrderDetailEntity detail : detailsByOrder.getOrDefault(orderId, new ArrayList<>())) {
                OrderDetailEntity existing = targetByFood.get(detail.getId().getFoodId());
                if (existing == null) {
                    OrderDetailEntity moved = OrderDetailEntity.builder()
                            .id(new OrderDetailId(targetId, detail.getId().getFoodId()))
                            .currentPrice(detail.getCurrentPrice())
                            .quantity(detail.getQuantity())
                            .foodName(detail.getFoodName())
                            .status(detail.getStatus())
                            .build();
                    targetByFood.put(moved.getId().getFoodId(), moved);
                    toSave.add(moved);
                } else {
                    existing.setQuantity(existing.getQuantity() + detail.getQuantity());
                    toSave.add(existing);
                }
                toDelete.add(detail);
            }
        }

        if (!toDelete.isEmpty()) {
            orderDetailRepository.deleteAll(toDelete);
        }
        if (!toSave.isEmpty()) {
            orderDetailRepository.saveAll(toSave);
        }

        for (Long orderId : distinctIds) {
            if (orderId.equals(targetId)) {
                continue;
            }
            orderRepository.deleteById(orderId);
        }

        List<OrderDetailEntity> mergedDetails = new ArrayList<>(targetByFood.values());
        BigDecimal totalPrice = mergedDetails.stream()
                .map(detail -> detail.getCurrentPrice() == null ? BigDecimal.ZERO
                        : detail.getCurrentPrice().multiply(BigDecimal.valueOf(detail.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        target.setTotalPrice(totalPrice);
        // Đơn đã gộp: đồng bộ bếp coi như đơn đã xác nhận.
        if (target.getStatus() == OrderStatus.WAIT_CONFIRM) {
            target.setStatus(OrderStatus.COOKING);
            mergedDetails.forEach(detail -> detail.setStatus(OrderDetailStatus.COOKING));
            orderDetailRepository.saveAll(mergedDetails);
        }
        orderRepository.save(target);

        List<Food> foods = mergedDetails.stream()
                .map(detail -> Food.builder()
                        .id(detail.getId().getFoodId())
                        .foodName(detail.getFoodName())
                        .quantity(detail.getQuantity())
                        .currentPrice(detail.getCurrentPrice())
                        .build())
                .collect(Collectors.toList());

        producerService.sendOrderMergedEvent(OrderMergedEvent.builder()
                .orderId(targetId)
                .mergedOrderIds(distinctIds)
                .foods(foods)
                .tableId(target.getTableId())
                .restaurantId(target.getRestaurantId())
                .floorId(target.getFloorId())
                .orderCreatedAt(target.getCreatedAt())
                .build());

        return orderAssembler.toDto(target, mergedDetails);
    }

    // ------------------------------------------------------------------
    // Kitchen event handlers
    // ------------------------------------------------------------------

    @Transactional
    public void handleFoodCooked(com.service.order.kafka.event.receive.FoodCompleteEvent event) {
        OrderDetailEntity detail = orderDetailRepository
                .findByIdOrderIdAndIdFoodId(event.getOrderId(), event.getFoodId());
        if (detail == null) {
            log.warn("Không tìm thấy order detail cho orderId={} foodId={}", event.getOrderId(),
                    event.getFoodId());
            return;
        }
        detail.setStatus(OrderDetailStatus.COOKED);
        orderDetailRepository.save(detail);
        refreshOrderStatus(event.getOrderId());
    }

    @Transactional
    public void handleFoodSoldOut(KitchenFoodSoldOutEvent event) {
        OrderDetailEntity detail = orderDetailRepository
                .findByIdOrderIdAndIdFoodId(event.getOrderId(), event.getFoodId());
        if (detail == null) {
            return;
        }
        detail.setStatus(OrderDetailStatus.SOLD_OUT);
        orderDetailRepository.save(detail);

        OrderEntity order = findById(event.getOrderId());
        if (order != null && (order.getStatus() == OrderStatus.COMPLETED
                || order.getStatus() == OrderStatus.PENDING)) {
            BigDecimal amount = detail.getCurrentPrice() == null ? BigDecimal.ZERO
                    : detail.getCurrentPrice().multiply(BigDecimal.valueOf(detail.getQuantity()));
            refundSoldOutItem(order.getId(), amount, event.getReason());
        }

        refreshOrderStatus(event.getOrderId());
    }

    private void refundSoldOutItem(Long orderId, BigDecimal amount, String reason) {
        try {
            var response = paymentRefundClient.refundPartial(PartialRefundRequest.builder()
                    .orderId(orderId)
                    .amount(amount)
                    .reason(reason == null ? "Món hết hàng" : reason)
                    .build());
            if (response == null || response.getBody() == null || !response.getBody().isSuccess()) {
                log.warn("Hoàn tiền món hết hàng thất bại cho orderId={}", orderId);
            }
        } catch (Exception e) {
            log.error("Không thể gọi payment refund cho orderId={}: {}", orderId, e.getMessage());
        }
    }

    public void handleOrderCompletedFromKitchen(Long orderId) {
        OrderEntity entity = findById(orderId);
        if (entity != null && entity.getStatus() != OrderStatus.COMPLETED) {
            entity.setStatus(OrderStatus.COOKED);
            orderRepository.save(entity);
        }
    }

    /** Cập nhật trạng thái order dựa trên trạng thái các detail, chỉ tiến không lùi. */
    private void refreshOrderStatus(Long orderId) {
        OrderEntity order = findById(orderId);
        if (order == null || order.getStatus() == OrderStatus.COMPLETED) {
            return;
        }
        List<OrderDetailEntity> details = orderDetailRepository.findByIdOrderId(orderId);
        if (details.isEmpty()) {
            return;
        }

        boolean anyWaiting = details.stream()
                .anyMatch(d -> d.getStatus() == OrderDetailStatus.WAIT_CONFIRM);
        boolean anyCooking = details.stream()
                .anyMatch(d -> d.getStatus() == OrderDetailStatus.COOKING);

        OrderStatus next = null;
        if (anyWaiting) {
            next = OrderStatus.WAIT_CONFIRM;
        } else if (anyCooking) {
            next = OrderStatus.COOKING;
        } else {
            next = OrderStatus.COOKED;
        }

        int orderRank = rank(order.getStatus());
        int nextRank = rank(next);
        if (nextRank > orderRank) {
            order.setStatus(next);
            orderRepository.save(order);
        }
    }

    private int rank(OrderStatus status) {
        return switch (status) {
            case WAIT_CONFIRM -> 0;
            case COOKING -> 1;
            case COOKED -> 2;
            case PENDING -> 3;
            case COMPLETED -> 4;
        };
    }

}
