package com.service.menu.combo.response;

import java.time.Instant;
import java.util.List;

import com.service.menu.combo_detail.response.ComboDetailDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class ComboDto {
    private Long id;

    private String name;

    private Instant createdAt;

    private Instant updatedAt;

    private List<ComboDetailDto> comboDetailDtos;
}
