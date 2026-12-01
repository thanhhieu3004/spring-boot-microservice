package com.service.payment.transaction.entity;

import java.util.Set;

/**
 * Trạng thái giao dịch thanh toán.
 *
 * <pre>
 * PENDING -> PROCESSING -> PAID
 *                       -> FAILED
 * PAID    -> REFUNDED
 *         -> REFUND_FAILED
 * </pre>
 */
public enum TransactionStatus {
    PENDING, // Tạo transaction, chờ user thanh toán
    PROCESSING, // User đang ở trang bank/VNPAY/MoMo
    PAID, // Webhook verified thành công
    FAILED, // Webhook thất bại / timeout / user hủy
    REFUNDED, // Hoàn tiền toàn phần
    REFUND_FAILED; // Hoàn tiền thất bại

    public Set<TransactionStatus> nextValidStatuses() {
        return switch (this) {
            case PENDING -> Set.of(PROCESSING, PAID, FAILED);
            case PROCESSING -> Set.of(PAID, FAILED);
            case PAID -> Set.of(REFUNDED, REFUND_FAILED);
            case FAILED, REFUNDED, REFUND_FAILED -> Set.of();
        };
    }

    public Boolean canTransitionTo(TransactionStatus status) {
        return nextValidStatuses().contains(status);
    }
}
