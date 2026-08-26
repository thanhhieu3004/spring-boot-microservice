package com.service.restaurant.table.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor @Data @Builder
public class TableUpdateRequest {
    private int maxPerson;
    private String qrCode;
    private Long tableId;
}
