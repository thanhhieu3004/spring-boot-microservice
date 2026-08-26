package com.service.menu.combo.service;

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.service.menu.combo.assembler.ComboAssembler;
import com.service.menu.combo.entity.ComboEntity;
import com.service.menu.combo.repository.ComboRepository;
import com.service.menu.combo.request.ComboCreateRequest;
import com.service.menu.combo.request.ComboUpdateRequest;
import com.service.menu.combo.response.ComboDto;
import com.service.menu.combo_detail.entity.ComboDetailEntity;
import com.service.menu.combo_detail.repository.ComboDetailRepository;
import com.service.menu.combo_detail.request.ComboDetailRequest;
import com.service.menu.combo_detail.service.ComboDetailService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComboService {
    private final ComboRepository repository;
    private final ComboDetailService comboDetailService;
    private final ComboAssembler comboAssembler;
    private final ComboDetailRepository comboDetailRepository;

    @Cacheable(value = "combo", key = "'all'")
    public List<ComboDto> findAllDto() {
        List<ComboEntity> comboEntities = repository.findAll();
        List<ComboDto> lComboDtos = comboEntities.stream()
                .map(entity -> {
                    List<ComboDetailEntity> comboDetailEntities = comboDetailService.findByComboId(entity.getId());
                    return comboAssembler.toDto(entity, comboDetailEntities);
                })
                .collect(Collectors.toList());
        return lComboDtos;
    }

    public ComboEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    @CacheEvict(value = "combo", key = "'all'")
    public ComboDto create(ComboCreateRequest request) {
        try {
            ComboEntity entity = ComboEntity.builder().name(request.getName()).build();
            entity = repository.save(entity);

            for(ComboDetailRequest comboDetailRequest : request.getDetails()){
                comboDetailRequest.setComboId(entity.getId());
            }
            List<ComboDetailEntity> lComboDetailEntities = comboDetailService.createAll(request.getDetails());
            return comboAssembler.toDto(entity, lComboDetailEntities);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @CacheEvict(value = "combo", key = "'all'")
    @Transactional
    public void delete(Long id) {
        ComboEntity entity = repository.findById(id).orElse(null);
        if(entity == null) return;
        List<ComboDetailEntity> lComboDetailEntities = comboDetailRepository.findByIdComboId(id);

        comboDetailRepository.deleteAll(lComboDetailEntities);
        repository.delete(entity);
    }

    @Transactional
    @CacheEvict(value = "combo", key = "'all'")
    public ComboDto update(ComboUpdateRequest request) {
        try {
            ComboEntity entity = repository.findById(request.getComboId()).orElse(null);
            entity.setName(request.getName());
            entity = repository.save(entity);

            List<ComboDetailEntity> lComboDetailEntities = comboDetailRepository.findByIdComboId(entity.getId());
            comboDetailRepository.deleteAll(lComboDetailEntities);

            List<ComboDetailEntity> newLComboDetailEntities = comboDetailService.createAll(request.getDetails());
            return comboAssembler.toDto(entity, newLComboDetailEntities);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
