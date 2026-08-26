package com.service.restaurant.table.request;

import com.service.restaurant.table.entity.TableStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatus {
    private Long id;
    private TableStatus status;
}
