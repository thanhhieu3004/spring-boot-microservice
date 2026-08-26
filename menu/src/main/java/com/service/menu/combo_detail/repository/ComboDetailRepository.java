package com.service.menu.combo_detail.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.menu.combo_detail.entity.ComboDetailEntity;
import com.service.menu.combo_detail.entity.ComboDetailId;

@Repository
public interface ComboDetailRepository extends JpaRepository<ComboDetailEntity, ComboDetailId>{
    public List<ComboDetailEntity> findByIdComboId(Long comboId);
}
