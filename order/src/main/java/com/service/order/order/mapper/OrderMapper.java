package com.service.order.order.mapper;

import org.mapstruct.Mapper;

import com.service.order.order.entity.OrderEntity;
import com.service.order.order.response.dto.OrderDto;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderDto toDto (OrderEntity entity);
}
