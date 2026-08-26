package com.service.order.order.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.service.order.kafka.event.send.OrderConfirmedEvent;
import com.service.order.kafka.event.send.OrderDeleteEvent;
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

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProducerService producerService;
    private final OrderAssembler orderAssembler;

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

            OrderDto orderDto = orderAssembler.toDto(newEntity, newLDetailEntities);
            return orderDto;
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

        OrderDeleteEvent event = OrderDeleteEvent.builder()
                .orderId(id)
                .build();
        producerService.sendOrderDeletedEvent(event);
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
        List<OrderEntity> orderPage = orderRepository.findAll();

        List<OrderDto> orderDtoPage = orderPage.stream()
                .map(orderEntity -> {
                    List<OrderDetailEntity> lDetailEntities = orderDetailRepository
                            .findByIdOrderId(orderEntity.getId());
                    return orderAssembler.toDto(orderEntity, lDetailEntities);
                })
                .collect(Collectors.toList());

        return orderDtoPage;
    }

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

        orderDetailRepository.deleteByIdOrderId(request.getId());
        List<OrderDetailEntity> list = new ArrayList<>();
        for (Food food : request.getFoods()) {
            OrderDetailId orderDetailId = new OrderDetailId(entity.getId(), food.getId());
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

        return orderAssembler.toDto(entity, newLDetailEntities);

    }

    public OrderEntity save(OrderEntity entity) {
        return orderRepository.save(entity);
    }

    public List<OrderDto> findByTableIdAndStatus(Long tableId, OrderStatus status) {
        List<OrderEntity> lOrderEntities = orderRepository.findByTableIdAndStatus(tableId, status);

        List<OrderDto> lOrderDtos = lOrderEntities.stream()
                .map(entity -> {
                    List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(entity.getId());
                    return orderAssembler.toDto(entity, lDetailEntities);
                })
                .collect(Collectors.toList());
        return lOrderDtos;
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
                                    .map(detail -> {
                                        Food food = Food.builder()
                                                    .currentPrice(detail.getCurrentPrice())
                                                    .quantity(detail.getQuantity())
                                                    .foodName(detail.getFoodName())
                                                    .id(detail.getId().getFoodId())
                                                    .build();
                                        return food;
                                    })
                                    .collect(Collectors.toList());

                OrderConfirmedEvent event = OrderConfirmedEvent.builder()
                                            .floorId(entity.getFloorId())
                                            .restaurantId(entity.getRestaurantId())
                                            .tableId(entity.getTableId())
                                            .orderCreatedAt(entity.getCreatedAt())
                                            .orderId(entity.getId())
                                            .foods(foods)
                                            .build();
                                            
                // send kafka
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
        List<OrderDto> lDtos = lEntities.stream()
                .map(entity -> {
                    List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(entity.getId());
                    return orderAssembler.toDto(entity, lDetailEntities);
                })
                .collect(Collectors.toList());
        return lDtos;
    }

    public List<OrderDto> findByCustomerTable(Long tableId) {
        List<OrderEntity> lOrderEntities = orderRepository.findByTableIdAndStatus(tableId,
                OrderStatus.valueOf("WAIT_CONFIRM"));
        lOrderEntities.addAll(orderRepository.findByTableIdAndStatus(tableId, OrderStatus.valueOf("COOKING")));
        lOrderEntities.addAll(orderRepository.findByTableIdAndStatus(tableId, OrderStatus.valueOf("COOKED")));

        List<OrderDto> lOrderDtos = new ArrayList<>();
        for (OrderEntity orderEntity : lOrderEntities) {
            List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(orderEntity.getId());
            lOrderDtos.add(orderAssembler.toDto(orderEntity, lDetailEntities));
        }

        return lOrderDtos;
    }

    public List<OrderDto> findByTableOrder(Long tableId) {
        List<OrderEntity> entities = orderRepository.findByTableId(tableId);
        List<OrderEntity> tmpEntities = entities.stream()
                .filter(entity -> entity.getStatus().equals(OrderStatus.COOKED)
                        || entity.getStatus().equals(OrderStatus.WAIT_CONFIRM)
                        || entity.getStatus().equals(OrderStatus.COOKING))
                .collect(Collectors.toList());

        List<OrderDto> lDtos = new ArrayList<>();
        for (OrderEntity entity : tmpEntities) {
            List<OrderDetailEntity> lDetailEntities = orderDetailRepository.findByIdOrderId(entity.getId());
            lDtos.add(orderAssembler.toDto(entity, lDetailEntities));
        }

        return lDtos;
    }

}
