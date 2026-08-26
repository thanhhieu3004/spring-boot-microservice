package com.service.reservation.reservation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.service.reservation.reservation.entity.ReserveEntity;
import com.service.reservation.reservation.entity.ReserveStatus;

@Repository
public interface ReservationRepository extends JpaRepository<ReserveEntity, Long>{
    public List<ReserveEntity> findByRestaurantId(Long id);
    public List<ReserveEntity> findByCustomerPhone(String customerPhone);

    public List<ReserveEntity> findByRestaurantIdAndFloorIdAndStatus(Long restaurantId, Long floorId, ReserveStatus status);


    public List<ReserveEntity> findByIdIn(List<Long> ids);
    public List<ReserveEntity> findByTableId(Long tableId);
}
