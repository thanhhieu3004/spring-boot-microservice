package com.service.restaurant.table.service;

import java.util.List;

import org.redisson.api.RedissonClient;

import org.springframework.stereotype.Service;

import com.service.restaurant.floor.entity.FloorEntity;
import com.service.restaurant.floor.service.FloorService;
import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.service.RestaurantService;
import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.entity.TableStatus;
import com.service.restaurant.table.repository.TableRepository;
import com.service.restaurant.table.request.CreateRequest;
import com.service.restaurant.table.request.TableUpdateRequest;
import com.service.restaurant.table.response.TableDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TableService {
    private final TableRepository tableRepository;
    private final FloorService floorService;
    private final RestaurantService restaurantService;
    private final RedissonClient redissonClient;

    public TableEntity getById(Long id) {
        return tableRepository.findById(id).orElse(null);
    }

    public List<TableEntity> findAll() {
        return tableRepository.findAll();
    }

    public TableEntity create(CreateRequest entity) {
        RestaurantEntity restaurantEntity = restaurantService.getById(entity.getRestaurantId());
        if(restaurantEntity == null) return null;

        FloorEntity floorEntity = floorService.getById(entity.getFloorId());
        if(floorEntity == null) return null;
        
        List<TableEntity> lTableEntities = tableRepository.findByFloorId(entity.getFloorId());
        for(TableEntity tableEntity : lTableEntities){
            if(tableEntity.getIndex() == entity.getIndex()){
                throw new RuntimeException("Số bàn đã tồn tại");
            }
        }

        TableEntity tableEntity = TableEntity.builder()
                .floorId(floorEntity.getId())
                .qrCode(entity.getQrCode())
                .index(entity.getIndex())
                .restaurantId(entity.getRestaurantId())
                .build();

        TableStatus status;
        if(floorEntity.getStatus().equals("INACTIVE")){
            status = TableStatus.BLOCKED;
        }
        else status = TableStatus.EMPTY;
        tableEntity.setStatus(status);

        return tableRepository.save(tableEntity);
    }

    public TableEntity findByRestaurantIdAndFloorIdAndId(Long restaurantId, Long floorId, Long tableId) {
        return tableRepository.findByRestaurantIdAndFloorIdAndId(restaurantId, floorId, tableId);
    }

    public TableEntity save(TableEntity entity) {
        return tableRepository.save(entity);
    }

    public TableDto findByQrCode(String qrCode) {
        TableEntity tableEntity = tableRepository.findByQrCode(qrCode);
        RestaurantEntity restaurantEntity = restaurantService.getById(tableEntity.getRestaurantId());
        FloorEntity floorEntity = floorService.getById(tableEntity.getFloorId());
        return TableDto.builder()
                .createdAt(tableEntity.getCreatedAt())
                .updatedAt(tableEntity.getUpdatedAt())
                .restaurantId(tableEntity.getRestaurantId())
                .floorId(tableEntity.getFloorId())
                .maxPerson(tableEntity.getMaxPerson())
                .qrCode(tableEntity.getQrCode())
                .index(tableEntity.getIndex())
                .status(tableEntity.getStatus().toString())
                .id(tableEntity.getId())
                .restaurantName(restaurantEntity.getName())
                .floorIndex(floorEntity.getIndex())
                .restaurantAddress(restaurantEntity.getAddress())
                .build();
    }

    public List<TableEntity> findByRestaurantIdAndFloorId(Long restaurantId, Long floorId) {
        return tableRepository.findByRestaurantIdAndFloorId(restaurantId, floorId);
    }

    public TableEntity empty(Long restarantId, Long floorId, Long tableId) {
        RestaurantEntity restaurantEntity = restaurantService.getById(restarantId);
        if (restaurantEntity == null)
            return null;
        if (restaurantEntity.getStatus().equals("INACTIVE")) {
            throw new RuntimeException("Nhà hàng đang tạm dừng hoạt động");
        }
        FloorEntity floorEntity = floorService.getById(floorId);
        if (floorEntity == null)
            return null;
        if (floorEntity.getStatus().equals("INACTIVE")) {
            throw new RuntimeException("Tầng đang tạm dừng hoạt động");
        }

        TableEntity tableEntity = tableRepository.findById(tableId).orElse(null);
        if (tableEntity == null)
            return null;
        if (!tableEntity.getStatus().canTransitionTo(TableStatus.EMPTY)) {
            throw new RuntimeException("Không thể đặt trạng thái bàn trống");
        }
        tableEntity.setStatus(TableStatus.EMPTY);
        return tableRepository.save(tableEntity);
    }

    public TableEntity block(Long tableId) {
        TableEntity tableEntity = tableRepository.findById(tableId).orElse(null);
        if (tableEntity == null)
            return null;
        tableEntity.setStatus(TableStatus.BLOCKED);
        return tableRepository.save(tableEntity);
    }

    public List<TableEntity> saveAll(List<TableEntity> list) {
        return tableRepository.saveAll(list);
    }

    public TableEntity update(TableUpdateRequest request) {
        TableEntity entity = tableRepository.findById(request.getTableId()).orElse(null);
        if (entity == null)
            return null;
        entity.setMaxPerson(request.getMaxPerson());
        entity.setQrCode(request.getQrCode());
        return tableRepository.save(entity);
    }

    public TableEntity findById(Long tableId){
        return tableRepository.findById(tableId).orElse(null);
    }

}
