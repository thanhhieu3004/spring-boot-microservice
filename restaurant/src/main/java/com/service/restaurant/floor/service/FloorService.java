package com.service.restaurant.floor.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.service.restaurant.floor.entity.FloorEntity;
import com.service.restaurant.floor.repository.FloorRepository;
import com.service.restaurant.floor.request.FloorCreateRequest;
import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.service.RestaurantService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FloorService {
    private final FloorRepository floorRepository;
    private final RestaurantService restaurantService;

    public FloorEntity getById(Long id){
        return floorRepository.findById(id).orElse(null);
    }

    public List<FloorEntity> findByRestaurantId(Long restaurantId){
        return floorRepository.findByRestaurantId(restaurantId);
    }

    public FloorEntity findByRestaurantIdAndId(Long restaurantId, Long floorId){
        return floorRepository.findByRestaurantIdAndId(restaurantId, floorId);
    }


    public FloorEntity create(FloorCreateRequest request){
        RestaurantEntity restaurantEntity = restaurantService.getById(request.getRestaurantId());
        if(restaurantEntity == null) throw new RuntimeException("Nhà hàng không tồn tại");

        String status;
        if(restaurantEntity.getStatus().equals("INACTIVE")){
            status = "INACTIVE";
        }
        else status = "ACTIVE";
        
        List<FloorEntity> floorEntities = floorRepository.findByRestaurantId(request.getRestaurantId());
        for(FloorEntity floorEntity : floorEntities){
            if(floorEntity.getIndex() == request.getIndex()){
                throw new RuntimeException("Số tầng đã tồn tại");
            }
        }

        FloorEntity floorEntity = FloorEntity.builder()
            .index(request.getIndex())
            .restaurantId(restaurantEntity.getId())
            .status(status)
            .build();
        return floorRepository.save(floorEntity);
    }

    @Transactional
    public void updateStatus(String status, Long restaurantId){
        floorRepository.updateStatus(status, restaurantId);
    }

    public void update(FloorEntity entity){
        floorRepository.save(entity);
    }

    public List<FloorEntity> findAll(){
        return floorRepository.findAll();
    }

    public List<FloorEntity> saveAll(List<FloorEntity> list){
        return floorRepository.saveAll(list);
    }

}
