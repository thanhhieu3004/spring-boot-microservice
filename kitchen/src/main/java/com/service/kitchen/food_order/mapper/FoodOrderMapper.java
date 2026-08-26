package com.service.kitchen.food_order.mapper;

import org.mapstruct.Mapper;

import com.service.kitchen.food_order.entity.FoodOrderEntity;
import com.service.kitchen.food_order.repsonse.dto.FoodOrderDto;

@Mapper(componentModel = "spring")
public interface FoodOrderMapper {
    FoodOrderDto toDto(FoodOrderEntity entity);
}