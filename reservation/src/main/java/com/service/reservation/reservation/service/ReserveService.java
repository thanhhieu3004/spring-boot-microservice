package com.service.reservation.reservation.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.reservation.reservation.client.RestaurantClient;
import com.service.reservation.reservation.entity.ReserveEntity;
import com.service.reservation.reservation.entity.ReserveStatus;
import com.service.reservation.reservation.repository.ReservationRepository;
import com.service.reservation.reservation.request.ReserveTableRequest;
import com.service.reservation.response.ApiResponse;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReserveService {
    private final ReservationRepository repository;
    private final RestaurantClient restaurantClient;

    public List<ReserveEntity> createAll(List<ReserveEntity> requests) {
        return repository.saveAll(requests);
    }

    public void reserveTable(ReserveTableRequest request, String userId) {
        try {
            List<ReserveEntity> lReserveEntities = repository.findByTableId(request.getTableId());
            if(lReserveEntities.size() > 0){
                for(ReserveEntity reserveEntity : lReserveEntities){
                    Instant startTime = reserveEntity.getCheckin().minus(3, ChronoUnit.HOURS);
                    Instant endTime = reserveEntity.getCheckin().plus(3, ChronoUnit.HOURS);
                    if(request.getCheckin().isAfter(startTime) && request.getCheckin().isBefore(endTime)){
                        throw new RuntimeException("Đã có lịch đặt bàn trong khung giờ checkin trước và sau 3 tiếng");
                    }
                }
            }

            ReserveEntity reserveEntity = ReserveEntity.builder()
                    .employeeId(userId)
                    .checkin(request.getCheckin())
                    .floorId(request.getFloorId())
                    .restaurantId(request.getRestaurantId())
                    .tableId(request.getTableId())
                    .customerPhone(request.getCustomerPhone())
                    .note(request.getNote())
                    .numberOfGuests(request.getNumberOfGuests())
                    .customerName(request.getCustomerName())
                    .status(ReserveStatus.CONFIRMED)
                    .build();
                    
            repository.save(reserveEntity);
        } catch (FeignException e) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();

                ApiResponse<?> response =
                        objectMapper.readValue(
                                e.contentUTF8(),
                                ApiResponse.class
                        );

                throw new RuntimeException(response.getMessage());

            } catch (JsonProcessingException ex) {
                throw new RuntimeException(ex.getMessage());
            }
        }
    }

    public List<ReserveEntity> findAll() {
        return repository.findAll();
    }

    public ReserveEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public ReserveEntity checkinReserve(Long id, String userId) {
        ReserveEntity reserveEntity = findById(id);
        if (reserveEntity != null) {
            reserveEntity.setStatus(ReserveStatus.CHECKED_IN);
            reserveEntity.setEmployeeId(userId);
            repository.save(reserveEntity);
        } else{
            throw new RuntimeException("Lịch đặt bàn không tồn tại");
        }
        return reserveEntity;
    }

    public ReserveEntity cancelReserve(Long id, String userId) {
        ReserveEntity reserveEntity = findById(id);
        // if (reserveEntity != null && reserveEntity.getStatus().canTransitionTo(ReserveStatus.CANCELLED)) {
        //     reserveEntity.setEmployeeId(userId);
        //     reserveEntity.setStatus(ReserveStatus.CANCELLED);
        //     repository.save(reserveEntity);
            
        // }
        repository.delete(reserveEntity);
        return null;
    }

    public List<ReserveEntity> findByRestaurantId(Long id){
        return repository.findByRestaurantId(id);
    }

    public List<ReserveEntity> findByCustomerPhone(String phone){
        return repository.findByCustomerPhone(phone);
    }

    public List<ReserveEntity> findReservationForReserve(Long restaurantId, Long floorId){
        return repository.findByRestaurantIdAndFloorIdAndStatus(restaurantId, floorId, ReserveStatus.CONFIRMED);
    }

    public int deleteByStatusCheckin(List<Long> ids){
        List<ReserveEntity> lReserveEntities = repository.findByIdIn(ids);
        if(lReserveEntities.size() == 0){
            return 0;
        }
        for(ReserveEntity entity : lReserveEntities){
            if(!entity.getStatus().equals(ReserveStatus.CHECKED_IN)) return 0;
        }
        repository.deleteAll(lReserveEntities);
        return lReserveEntities.size();
    }

}
