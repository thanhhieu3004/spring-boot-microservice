package com.service.menu.combo_detail.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.service.menu.combo_detail.entity.ComboDetailEntity;
import com.service.menu.combo_detail.entity.ComboDetailId;
import com.service.menu.combo_detail.repository.ComboDetailRepository;
import com.service.menu.combo_detail.request.ComboDetailRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComboDetailService {
    private final ComboDetailRepository repository;

    public List<ComboDetailEntity> findByComboId(Long comboId) {
        return repository.findByIdComboId(comboId);
    }

    public List<ComboDetailEntity> createAll(List<ComboDetailRequest> requests){
        List<ComboDetailEntity> comboDetailEntities = new ArrayList<>();
        for(ComboDetailRequest request : requests){
            ComboDetailId comboDetailId = new ComboDetailId(request.getFoodId(),
                                            request.getComboId());
            ComboDetailEntity entity = ComboDetailEntity.builder().id(comboDetailId).build();
            comboDetailEntities.add(entity);
        }
        return repository.saveAll(comboDetailEntities);
    }

    public List<ComboDetailEntity> updateAll(List<ComboDetailRequest> requests){
        List<ComboDetailEntity> comboDetailEntities = new ArrayList<>();
        for(ComboDetailRequest request : requests){
            ComboDetailId comboDetailId = new ComboDetailId(request.getFoodId(),
                                            request.getComboId());
            ComboDetailEntity entity = ComboDetailEntity.builder().id(comboDetailId).build();
            comboDetailEntities.add(entity);
        }

        repository.deleteAll(comboDetailEntities);
        return repository.saveAll(comboDetailEntities);
    }
}
