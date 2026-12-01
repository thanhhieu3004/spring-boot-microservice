package com.service.reservation.reservation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.service.reservation.reservation.entity.ReserveEntity;
import com.service.reservation.reservation.entity.ReserveStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface ReservationRepository extends JpaRepository<ReserveEntity, Long> {
    List<ReserveEntity> findByRestaurantId(Long id);

    List<ReserveEntity> findByCustomerPhone(String customerPhone);

    List<ReserveEntity> findByRestaurantIdAndFloorIdAndStatus(Long restaurantId, Long floorId, ReserveStatus status);

    List<ReserveEntity> findByIdIn(List<Long> ids);

    List<ReserveEntity> findByTableId(Long tableId);

    /**
     * Khoá các bản ghi reservation hiện có của bàn trong transaction hiện tại
     * (SELECT ... FOR UPDATE). Kết hợp isolation SERIALIZABLE để chặn cả trường hợp
     * chưa có bản ghi nào (phantom read).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ReserveEntity r WHERE r.tableId = :tableId")
    List<ReserveEntity> findByTableIdForUpdate(@Param("tableId") Long tableId);
}
