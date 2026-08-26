package com.service.menu.combo.request;

import java.util.List;

import com.service.menu.combo_detail.request.ComboDetailRequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ComboUpdateRequest {
    private Long comboId;
    private String name;
    List<ComboDetailRequest> details;
}
