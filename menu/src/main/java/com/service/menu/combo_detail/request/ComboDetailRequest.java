package com.service.menu.combo_detail.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ComboDetailRequest {
    public Long comboId;
    public Long foodId;
}
