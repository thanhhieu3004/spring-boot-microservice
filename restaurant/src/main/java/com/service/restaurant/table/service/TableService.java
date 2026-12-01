package com.service.restaurant.table.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import com.service.restaurant.floor.entity.FloorEntity;
import com.service.restaurant.floor.service.FloorService;
import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.service.RestaurantService;
import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.entity.TableStatus;
import com.service.restaurant.table.repository.TableRepository;
import com.service.restaurant.table.repository.TableRepository.TableQrCodeView;
import com.service.restaurant.table.request.CreateRequest;
import com.service.restaurant.table.request.TableUpdateRequest;
import com.service.restaurant.table.response.TableDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TableService {
    private static final long LOCK_WAIT_SECONDS = 3;
    private static final long LOCK_LEASE_SECONDS = 10;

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
        if (restaurantEntity == null)
            return null;

        FloorEntity floorEntity = floorService.getById(entity.getFloorId());
        if (floorEntity == null)
            return null;

        List<TableEntity> lTableEntities = tableRepository.findByFloorId(entity.getFloorId());
        for (TableEntity tableEntity : lTableEntities) {
            if (tableEntity.getIndex() == entity.getIndex()) {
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
        if (floorEntity.getStatus().equals("INACTIVE")) {
            status = TableStatus.BLOCKED;
        } else
            status = TableStatus.EMPTY;
        tableEntity.setStatus(status);

        return tableRepository.save(tableEntity);
    }

    public TableEntity findByRestaurantIdAndFloorIdAndId(Long restaurantId, Long floorId, Long tableId) {
        return tableRepository.findByRestaurantIdAndFloorIdAndId(restaurantId, floorId, tableId);
    }

    public TableEntity save(TableEntity entity) {
        return tableRepository.save(entity);
    }

    /** 1 query JOIN thay cho 3 query riêng lẻ (bàn + nhà hàng + tầng). */
    public TableDto findByQrCode(String qrCode) {
        TableQrCodeView view = tableRepository.findByQrCodeWithRelations(qrCode);
        if (view == null) {
            throw new RuntimeException("Không tìm thấy bàn với qrCode: " + qrCode);
        }
        return TableDto.builder()
                .createdAt(view.getCreatedAt())
                .updatedAt(view.getUpdatedAt())
                .restaurantId(view.getRestaurantId())
                .floorId(view.getFloorId())
                .maxPerson(view.getMaxPerson())
                .qrCode(view.getQrCode())
                .index(view.getIndex())
                .status(view.getStatus())
                .id(view.getId())
                .restaurantName(view.getRestaurantName())
                .floorIndex(view.getFloorIndex())
                .restaurantAddress(view.getRestaurantAddress())
                .build();
    }

    public List<TableEntity> findByRestaurantIdAndFloorId(Long restaurantId, Long floorId) {
        return tableRepository.findByRestaurantIdAndFloorId(restaurantId, floorId);
    }

    public TableEntity empty(Long restarantId, Long floorId, Long tableId) {
        RLock lock = lockForTable(tableId);
        try {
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
        } finally {
            unlock(lock);
        }
    }

    public TableEntity block(Long tableId) {
        RLock lock = lockForTable(tableId);
        try {
            TableEntity tableEntity = tableRepository.findById(tableId).orElse(null);
            if (tableEntity == null)
                return null;
            if (tableEntity.getStatus() == TableStatus.BLOCKED) {
                return tableEntity;
            }
            if (!tableEntity.getStatus().canTransitionTo(TableStatus.BLOCKED)) {
                throw new RuntimeException("Không thể block bàn ở trạng thái " + tableEntity.getStatus());
            }
            tableEntity.setStatus(TableStatus.BLOCKED);
            return tableRepository.save(tableEntity);
        } finally {
            unlock(lock);
        }
    }

    public List<TableEntity> saveAll(List<TableEntity> list) {
        return tableRepository.saveAll(list);
    }

    public TableEntity update(TableUpdateRequest request) {
        RLock lock = lockForTable(request.getTableId());
        try {
            TableEntity entity = tableRepository.findById(request.getTableId()).orElse(null);
            if (entity == null)
                return null;
            entity.setMaxPerson(request.getMaxPerson());
            entity.setQrCode(request.getQrCode());
            return tableRepository.save(entity);
        } finally {
            unlock(lock);
        }
    }

    public TableEntity findById(Long tableId) {
        return tableRepository.findById(tableId).orElse(null);
    }

    private RLock lockForTable(Long tableId) {
        RLock lock = redissonClient.getLock("table:" + tableId);
        try {
            if (!lock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS)) {
                throw new RuntimeException("Bàn đang được xử lý bởi thao tác khác, vui lòng thử lại");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Bị gián đoạn khi lấy khoá bàn " + tableId, e);
        }
        return lock;
    }

    private void unlock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
