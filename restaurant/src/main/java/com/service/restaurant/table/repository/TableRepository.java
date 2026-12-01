package com.service.restaurant.table.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.service.restaurant.table.entity.TableEntity;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {
        TableEntity findByRestaurantIdAndFloorIdAndId(Long restaurantId, Long floorId, Long tableId);

        TableEntity findByQrCode(String qrCode);

        List<TableEntity> findByRestaurantIdAndFloorId(Long restaurantId, Long floorId);

        List<TableEntity> findByFloorId(Long floorId);

        /**
         * Lấy bàn + nhà hàng + tầng trong 1 query duy nhất (tránh N+1).
         */
        @Query(value = """
                SELECT t.id AS id,
                       t.restaurant_id AS "restaurantId",
                       t.floor_id AS "floorId",
                       t."index" AS "index",
                       t.qr_code AS "qrCode",
                       t.status AS status,
                       t.max_person AS "maxPerson",
                       t.created_at AS "createdAt",
                       t.updated_at AS "updatedAt",
                       r.name AS "restaurantName",
                       r.address AS "restaurantAddress",
                       f."index" AS "floorIndex"
                FROM tables t
                JOIN restaurants r ON r.id = t.restaurant_id
                JOIN floors f ON f.id = t.floor_id
                WHERE t.qr_code = :qrCode
                """, nativeQuery = true)
        TableQrCodeView findByQrCodeWithRelations(@Param("qrCode") String qrCode);

        interface TableQrCodeView {
                Long getId();

                Long getRestaurantId();

                Long getFloorId();

                int getIndex();

                String getQrCode();

                String getStatus();

                int getMaxPerson();

                Instant getCreatedAt();

                Instant getUpdatedAt();

                String getRestaurantName();

                String getRestaurantAddress();

                int getFloorIndex();
        }
}
