package com.service.menu.combo_detail.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "combo_details")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ComboDetailEntity {
    @EmbeddedId
    private ComboDetailId id;

    @Column(name = "created_at")
    @CreationTimestamp
    private Instant createdAt;
}
