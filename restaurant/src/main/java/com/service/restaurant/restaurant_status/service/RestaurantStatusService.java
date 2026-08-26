package com.service.restaurant.restaurant_status.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.restaurant.floor.entity.FloorEntity;
import com.service.restaurant.floor.service.FloorService;
import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.service.RestaurantService;
import com.service.restaurant.table.entity.TableEntity;
import com.service.restaurant.table.entity.TableStatus;
import com.service.restaurant.table.service.TableService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantStatusService {
    private final RestaurantService restaurantService;
    private final FloorService floorService;
    private final TableService tableService;

    public void updateStatusRestaurant(Long restaurantId, String status) {
        RestaurantEntity restaurantEntity = restaurantService.getById(restaurantId);
        if(restaurantEntity == null) return;
        restaurantEntity.setStatus(status);
        restaurantService.save(restaurantEntity);

        List<FloorEntity> lFloorEntities = floorService.findByRestaurantId(restaurantId);
        if(lFloorEntities.size() == 0){
            return;
        }
        for(FloorEntity floorEntity : lFloorEntities){
            floorEntity.setStatus(status);
        }
        floorService.saveAll(lFloorEntities);

        for(FloorEntity floorEntity : lFloorEntities){
            List<TableEntity> lTableEntities = tableService.findByRestaurantIdAndFloorId(restaurantId, floorEntity.getId());
            if(lTableEntities.size() == 0){
                return;
            }
            for(TableEntity tableEntity : lTableEntities){
                if(status.equals("ACTIVE"))
                    tableEntity.setStatus(TableStatus.EMPTY);
                else tableEntity.setStatus(TableStatus.BLOCKED);
            }
            tableService.saveAll(lTableEntities);
        }
    }

    public void updateStatusFloor(Long restaurantId, Long floorId, String status){
        if(status.equals("ACTIVE")){
            RestaurantEntity restaurantEntity = restaurantService.getById(restaurantId);
            if(restaurantEntity == null) return;
            if(restaurantEntity.getStatus().equals("INACTIVE")){
                throw new RuntimeException("Nhà hàng đang tạm ngừng hoạt động");
            }
        }

        FloorEntity entity = floorService.getById(floorId);
        if(entity == null) return;
        entity.setStatus(status);
        floorService.update(entity);

        List<TableEntity> lTableEntities = tableService.findByRestaurantIdAndFloorId(restaurantId, floorId);
        for(TableEntity tableEntity : lTableEntities){
            if(status.equals("ACTIVE")) tableEntity.setStatus(TableStatus.EMPTY);
            else tableEntity.setStatus(TableStatus.BLOCKED);
        }
        tableService.saveAll(lTableEntities);
    }
}
