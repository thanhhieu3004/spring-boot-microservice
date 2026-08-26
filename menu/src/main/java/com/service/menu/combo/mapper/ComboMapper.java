package com.service.menu.combo.mapper;

import org.mapstruct.Mapper;

import com.service.menu.combo.entity.ComboEntity;
import com.service.menu.combo.response.ComboDto;

@Mapper(componentModel = "spring")
public interface ComboMapper {
    public ComboDto toDto(ComboEntity entity);
}
