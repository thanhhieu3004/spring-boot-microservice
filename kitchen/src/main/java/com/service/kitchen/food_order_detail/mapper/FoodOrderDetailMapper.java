package com.service.kitchen.food_order_detail.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.food_order_detail.response.dto.FoodOrderDetailDto;

@Mapper(componentModel = "spring")
public interface FoodOrderDetailMapper {
    @Mapping(target = "foodId", source = "id.foodId")
    @Mapping(target = "foodOrderId", source = "id.foodOrderId")
    FoodOrderDetailDto toDto(FoodOrderDetailEntity entity);

    List<FoodOrderDetailDto> toDtos(List<FoodOrderDetailEntity> entities);
}
