package com.service.customer.loyalty_point.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;

@Repository
public interface LoyaltyPointRepository extends JpaRepository<LoyaltyPointEntity, Long> {
    List<LoyaltyPointEntity> findByCustomerId(Long customerId);

    boolean existsByInvoiceId(Long invoiceId);

    boolean existsByOrderId(Long orderId);

    @Query("SELECT COALESCE(SUM(l.point), 0) FROM LoyaltyPointEntity l WHERE l.customerId = :customerId")
    int sumPointByCustomerId(@Param("customerId") Long customerId);
}
