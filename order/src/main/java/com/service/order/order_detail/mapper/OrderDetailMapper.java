package com.service.order.order_detail.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.service.order.order_detail.entity.OrderDetailEntity;
import com.service.order.order_detail.response.dto.OrderDetailDto;

@Mapper(componentModel = "spring")
public interface OrderDetailMapper {
    List<OrderDetailDto> toDtos(List<OrderDetailEntity> entity);
}
