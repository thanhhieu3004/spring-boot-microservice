package com.service.reservation.reservation.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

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
    private static final long SLOT_HOURS = 3;

    private final ReservationRepository repository;
    private final RestaurantClient restaurantClient;

    public List<ReserveEntity> createAll(List<ReserveEntity> requests) {
        return repository.saveAll(requests);
    }

    /**
     * Đặt bàn có chống double-booking.
     *
     * <p>
     * Dùng transaction SERIALIZABLE + SELECT ... FOR UPDATE trên các reservation
     * hiện có của bàn. SERIALIZABLE xử lý cả trường hợp hai request đồng thời cùng
     * tạo bản ghi đầu tiên (phantom read): PostgreSQL sẽ abort một transaction.
     * </p>
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void reserveTable(ReserveTableRequest request, String userId) {
        try {
            List<ReserveEntity> lReserveEntities = repository.findByTableIdForUpdate(request.getTableId());
            for (ReserveEntity reserveEntity : lReserveEntities) {
                if (reserveEntity.getStatus() == ReserveStatus.CANCELLED) {
                    continue;
                }
                Instant startTime = reserveEntity.getCheckin().minus(SLOT_HOURS, ChronoUnit.HOURS);
                Instant endTime = reserveEntity.getCheckin().plus(SLOT_HOURS, ChronoUnit.HOURS);
                if (request.getCheckin().isAfter(startTime) && request.getCheckin().isBefore(endTime)) {
                    throw new RuntimeException("Đã có lịch đặt bàn trong khung giờ checkin trước và sau 3 tiếng");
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
                ApiResponse<?> response = objectMapper.readValue(e.contentUTF8(), ApiResponse.class);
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

    @Transactional
    public ReserveEntity checkinReserve(Long id, String userId) {
        ReserveEntity reserveEntity = findById(id);
        if (reserveEntity == null) {
            throw new RuntimeException("Lịch đặt bàn không tồn tại");
        }
        if (!reserveEntity.getStatus().canTransitionTo(ReserveStatus.CHECKED_IN)) {
            throw new RuntimeException("Không thể checkin lịch đặt bàn ở trạng thái " + reserveEntity.getStatus());
        }
        reserveEntity.setStatus(ReserveStatus.CHECKED_IN);
        reserveEntity.setEmployeeId(userId);
        repository.save(reserveEntity);
        return reserveEntity;
    }

    public ReserveEntity cancelReserve(Long id, String userId) {
        return cancelReserve(id, userId, null);
    }

    /** Huỷ đặt bàn bằng cách cập nhật trạng thái thay vì xoá bản ghi. */
    @Transactional
    public ReserveEntity cancelReserve(Long id, String userId, String reason) {
        ReserveEntity reserveEntity = findById(id);
        if (reserveEntity == null) {
            throw new RuntimeException("Lịch đặt bàn không tồn tại");
        }
        if (!reserveEntity.getStatus().canTransitionTo(ReserveStatus.CANCELLED)) {
            throw new RuntimeException("Không thể huỷ lịch đặt bàn ở trạng thái " + reserveEntity.getStatus());
        }
        reserveEntity.setStatus(ReserveStatus.CANCELLED);
        reserveEntity.setEmployeeId(userId);
        reserveEntity.setCancelledBy(userId);
        reserveEntity.setCancelledAt(Instant.now());
        reserveEntity.setCancelReason(reason);
        return repository.save(reserveEntity);
    }

    public List<ReserveEntity> findByRestaurantId(Long id) {
        return repository.findByRestaurantId(id);
    }

    public List<ReserveEntity> findByCustomerPhone(String phone) {
        return repository.findByCustomerPhone(phone);
    }

    public List<ReserveEntity> findReservationForReserve(Long restaurantId, Long floorId) {
        return repository.findByRestaurantIdAndFloorIdAndStatus(restaurantId, floorId, ReserveStatus.CONFIRMED);
    }

    /**
     * Option A: dọn dẹp các reservation đã CHECKED_IN. Chỉ xoá những bản ghi
     * CHECKED_IN, bỏ qua các bản ghi khác thay vì huỷ toàn bộ như logic cũ.
     */
    @Transactional
    public int deleteCheckedInReservations(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        List<ReserveEntity> checkedIn = repository.findByIdIn(ids).stream()
                .filter(entity -> entity.getStatus() == ReserveStatus.CHECKED_IN)
                .collect(Collectors.toList());
        if (checkedIn.isEmpty()) {
            return 0;
        }
        repository.deleteAll(checkedIn);
        return checkedIn.size();
    }
}
