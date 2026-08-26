package com.service.menu.combo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.menu.combo.entity.ComboEntity;

@Repository
public interface ComboRepository extends JpaRepository<ComboEntity, Long>{
}
