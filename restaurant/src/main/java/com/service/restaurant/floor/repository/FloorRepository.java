package com.service.restaurant.floor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.service.restaurant.floor.entity.FloorEntity;

@Repository
public interface FloorRepository extends JpaRepository<FloorEntity, Long>{
    public FloorEntity findByRestaurantIdAndId(Long restaurantId, Long floorId);
    public List<FloorEntity> findByRestaurantId(Long restaurantId);

    @Modifying
    @Query("""
        UPDATE FloorEntity f
        SET f.status = :status
        WHERE f.restaurantId = :restaurantId 
    """)
    public void updateStatus(@Param("status") String status, @Param("restaurantId") Long restaurantId);
}
