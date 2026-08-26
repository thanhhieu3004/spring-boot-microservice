package com.service.menu.combo_detail.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Builder @Data
public class ComboDetailDto {
    private Long comboId;
    private Long foodId;
    private Instant createdAt;
}
