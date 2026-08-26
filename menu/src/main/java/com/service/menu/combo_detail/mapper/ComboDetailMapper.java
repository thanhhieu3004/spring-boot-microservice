package com.service.menu.combo_detail.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service.menu.combo_detail.entity.ComboDetailEntity;
import com.service.menu.combo_detail.response.ComboDetailDto;

@Mapper(componentModel = "spring")
public interface ComboDetailMapper {
    @Mapping(target = "foodId", source = "id.foodId")
    @Mapping(target = "comboId", source = "id.comboId")
    ComboDetailDto toDto(ComboDetailEntity entity);

    List<ComboDetailDto> toDtos(List<ComboDetailEntity> list);
}
