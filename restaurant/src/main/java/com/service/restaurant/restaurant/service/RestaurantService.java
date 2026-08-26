package com.service.restaurant.restaurant.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.service.restaurant.restaurant.entity.RestaurantEntity;
import com.service.restaurant.restaurant.repository.RestaurantRepository;
import com.service.restaurant.restaurant.request.RestaurantCreateRequest;
import com.service.restaurant.restaurant.request.RestaurantUpdateRequest;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    public RestaurantEntity getById(Long id){
        return restaurantRepository.findById(id).orElse(null);
    }

    public RestaurantEntity create(RestaurantCreateRequest request){
        RestaurantEntity restaurantEntity = RestaurantEntity.builder()
            .name(request.getName())
            .address(request.getAddress())
            .phone(request.getPhone())
            .status("ACTIVE")
            .build();
        return restaurantRepository.save(restaurantEntity); 
    }

    public RestaurantEntity update(Long id, RestaurantUpdateRequest request){
        RestaurantEntity entity = getById(id);
        if(entity != null){
            entity.setName(request.getName());
            entity.setAddress(request.getAddress());
            entity.setPhone(request.getPhone());
            return restaurantRepository.save(entity);
        }
        return null;
    }

    public List<RestaurantEntity> findByStatus(String status){
        return restaurantRepository.findByStatus(status);
    }

    public List<RestaurantEntity> findAll(){
        return restaurantRepository.findAll();
    }

    public RestaurantEntity save(RestaurantEntity entity){
        return restaurantRepository.save(entity);
    }
    
}
