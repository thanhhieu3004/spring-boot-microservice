package com.service.kitchen.kafka.send;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát khi bếp báo hết món. Order Service cập nhật OrderDetail SOLD_OUT + hoàn tiền
 * món đó; Menu/Food Service cập nhật trạng thái món.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class KitchenFoodSoldOutEvent {
    private Long foodId;
    private String foodName;
    private Long orderId;
    private Long foodOrderId;
    private int quantity;
    private BigDecimal price;
    private String reason;
}
