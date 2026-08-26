package com.service.menu.combo_detail.entity;

import java.io.Serializable;

import com.service.menu.combo.entity.ComboEntity;
import com.service.menu.food.entity.FoodEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ComboDetailId implements Serializable  {
    @Column(name = "food_id")
    private Long foodId;

    @Column(name = "combo_id")
    private Long comboId;
}
