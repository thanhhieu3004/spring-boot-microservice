package com.service.restaurant.table.repository;

import java.util.List;

import org.hibernate.mapping.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.entity.TableStatus;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {
        public TableEntity findByRestaurantIdAndFloorIdAndId(Long restaurantId, Long floorId, Long tableId);

        public TableEntity findByQrCode(String qrCode);

        public List<TableEntity> findByRestaurantIdAndFloorId(Long restaurantId, Long floorId);

        public List<TableEntity> findByFloorId(Long floorId);


}
