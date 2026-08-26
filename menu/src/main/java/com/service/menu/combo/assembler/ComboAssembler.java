package com.service.menu.combo.assembler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.service.menu.combo.entity.ComboEntity;
import com.service.menu.combo.mapper.ComboMapper;
import com.service.menu.combo.response.ComboDto;
import com.service.menu.combo_detail.entity.ComboDetailEntity;
import com.service.menu.combo_detail.mapper.ComboDetailMapper;
import com.service.menu.combo_detail.response.ComboDetailDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ComboAssembler {
    private final ComboMapper comboMapper;
    private final ComboDetailMapper comboDetailMapper;

    public ComboDto toDto(ComboEntity comboEntity, List<ComboDetailEntity> comboDetailEntity){
        ComboDto comboDto = comboMapper.toDto(comboEntity);
        List<ComboDetailDto> list = comboDetailMapper.toDtos(comboDetailEntity);
        comboDto.setComboDetailDtos(list);
        return comboDto;
    }
}
