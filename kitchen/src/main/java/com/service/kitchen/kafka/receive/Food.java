package com.service.kitchen.kafka.receive;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Food {
    private Long id;
    private String foodName;
    private int quantity;
    private BigDecimal currentPrice;
}
