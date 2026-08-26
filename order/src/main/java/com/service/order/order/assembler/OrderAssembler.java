package com.service.order.order.assembler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.service.order.order.entity.OrderEntity;
import com.service.order.order.mapper.OrderMapper;
import com.service.order.order.response.dto.OrderDto;
import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.mapper.OrderDetailMapper;
import com.service.order.order_detail.response.dto.OrderDetailDto;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class OrderAssembler {
    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;

    public OrderDto toDto(OrderEntity orderEntity, List<OrderDetailEntity> orderDetailEntities){
        List<OrderDetailDto> orderDetailDtos = orderDetailMapper.toDtos(orderDetailEntities);
        OrderDto orderDto = orderMapper.toDto(orderEntity);
        orderDto.setOrderDetailDtos(orderDetailDtos);
        
        return orderDto;
    }
}
