// package com.service.customer.loyalty_point.service;

// import java.util.List;

// import org.springframework.stereotype.Service;

// import com.service.customer.customer.entity.CustomerEntity;
// import com.service.customer.customer.service.CustomerService;
// import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;
// import com.service.customer.loyalty_point.repository.LoyaltyPointRepository;
// import com.service.customer.loyalty_point.request.LoyaltyPointCreateRequest;

// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class LoyaltyPointService {
//     private final LoyaltyPointRepository loyaltyPointRepository;
//     private final CustomerService customerService;

//     public void create(LoyaltyPointCreateRequest request){
//         CustomerEntity customerEntity = customerService.findById(request.getCustomerId());
//         LoyaltyPointEntity loyaltyPointEntity = LoyaltyPointEntity.builder()
//                                                                 .customer(customerEntity)
//                                                                 .point(request.getPoint())
//                                                                 .build();
        
//         loyaltyPointRepository.save(loyaltyPointEntity); 
//     }

//     public List<LoyaltyPointEntity> findByCustomerId(Long customerId){
//         return loyaltyPointRepository.findByCustomerId(customerId);
//     }
// }
