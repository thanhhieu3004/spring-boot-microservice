package com.service.customer.loyalty_point.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.service.CustomerService;
import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;
import com.service.customer.loyalty_point.repository.LoyaltyPointRepository;
import com.service.customer.loyalty_point.request.LoyaltyPointCreateRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoyaltyPointService {
    private final LoyaltyPointRepository loyaltyPointRepository;
    private final CustomerService customerService;

    /** 1 điểm cho mỗi X VND (mặc định 0.01 = 100 VND -> 1 điểm). */
    @Value("${loyalty.point.rate:0.01}")
    private BigDecimal pointRate;

    @Transactional
    public LoyaltyPointEntity create(LoyaltyPointCreateRequest request) {
        CustomerEntity customer = customerService.findById(request.getCustomerId());
        if (customer == null) {
            throw new RuntimeException("Khách hàng không tồn tại: " + request.getCustomerId());
        }
        LoyaltyPointEntity entity = LoyaltyPointEntity.builder()
                .customerId(request.getCustomerId())
                .point(request.getPoint())
                .orderId(request.getOrderId())
                .invoiceId(request.getInvoiceId())
                .reason(request.getReason())
                .build();
        return loyaltyPointRepository.save(entity);
    }

    /**
     * Cộng điểm sau khi thanh toán thành công. Idempotent theo invoiceId/orderId
     * để Kafka giao lại message không cộng trùng.
     */
    @Transactional
    public LoyaltyPointEntity awardForPayment(CustomerEntity customer, Long orderId, Long invoiceId,
            BigDecimal totalPrice, int totalOrderItem) {
        if (customer == null) {
            return null;
        }
        if (invoiceId != null && loyaltyPointRepository.existsByInvoiceId(invoiceId)) {
            return null;
        }
        if (orderId != null && loyaltyPointRepository.existsByOrderId(orderId)) {
            return null;
        }

        int points = 0;
        if (totalPrice != null && pointRate != null) {
            points = totalPrice.multiply(pointRate).setScale(0, RoundingMode.DOWN).intValue();
        }
        if (points <= 0) {
            points = totalOrderItem;
        }
        if (points <= 0) {
            return null;
        }

        LoyaltyPointEntity entity = LoyaltyPointEntity.builder()
                .customerId(customer.getId())
                .point(points)
                .orderId(orderId)
                .invoiceId(invoiceId)
                .reason("Cộng điểm sau thanh toán")
                .build();
        return loyaltyPointRepository.save(entity);
    }

    /** Điều chỉnh điểm thủ công (có thể âm để đổi điểm). */
    @Transactional
    public LoyaltyPointEntity adjust(Long customerId, int point, String reason) {
        CustomerEntity customer = customerService.findById(customerId);
        if (customer == null) {
            throw new RuntimeException("Khách hàng không tồn tại: " + customerId);
        }
        if (point == 0) {
            throw new RuntimeException("Số điểm điều chỉnh phải khác 0");
        }
        LoyaltyPointEntity entity = LoyaltyPointEntity.builder()
                .customerId(customerId)
                .point(point)
                .reason(reason == null ? "Điều chỉnh điểm thủ công" : reason)
                .build();
        return loyaltyPointRepository.save(entity);
    }

    public List<LoyaltyPointEntity> findByCustomerId(Long customerId) {
        return loyaltyPointRepository.findByCustomerId(customerId);
    }

    public int getBalance(Long customerId) {
        return loyaltyPointRepository.sumPointByCustomerId(customerId);
    }
}
