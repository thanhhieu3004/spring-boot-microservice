package com.service.restaurant.table.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class DetailTable {
    private int totalPerson;
    private Long tableId;
    private Long floorId;
}
