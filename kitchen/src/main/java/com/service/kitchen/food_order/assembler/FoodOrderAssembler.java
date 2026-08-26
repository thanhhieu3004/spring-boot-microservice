package com.service.kitchen.food_order.assembler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.service.kitchen.food_order.entity.FoodOrderEntity;
import com.service.kitchen.food_order.mapper.FoodOrderMapper;
import com.service.kitchen.food_order.repsonse.dto.FoodOrderDto;
import com.service.kitchen.food_order_detail.entity.FoodOrderDetailEntity;
import com.service.kitchen.food_order_detail.mapper.FoodOrderDetailMapper;
import com.service.kitchen.food_order_detail.response.dto.FoodOrderDetailDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FoodOrderAssembler {
    private final FoodOrderDetailMapper foodOrderDetailMapper;
    private final FoodOrderMapper foodOrderMapper;

    public FoodOrderDto toDto(FoodOrderEntity foodOrderEntity, List<FoodOrderDetailEntity> foodOrderDetailEntities){
        FoodOrderDto foodOrderDto = foodOrderMapper.toDto(foodOrderEntity);
        List<FoodOrderDetailDto> foodOrderDetailDtos = foodOrderDetailMapper.toDtos(foodOrderDetailEntities);
        foodOrderDto.setLDetailDtos(foodOrderDetailDtos);
        return foodOrderDto;
    }

}
