// package com.service.customer.customer.assembler;

// import java.util.List;

// import org.springframework.stereotype.Component;

// import com.service.customer.customer.entity.CustomerEntity;
// import com.service.customer.customer.mapper.CustomerMapper;
// import com.service.customer.customer.response.dto.CustomerDto;
// import com.service.customer.loyalty_point.dto.LoyaltyPointDto;
// import com.service.customer.loyalty_point.entity.LoyaltyPointEntity;
// import com.service.customer.loyalty_point.mapper.LoyaltyPointMapper;

// import lombok.RequiredArgsConstructor;

// @Component
// @RequiredArgsConstructor
// public class CustomerAssembler {
//     private final CustomerMapper customerMapper;
//     private final LoyaltyPointMapper loyaltyPointMapper;

//     public CustomerDto toDto(CustomerEntity customerEntity, List<LoyaltyPointEntity> list) {
//         CustomerDto customerDto = customerMapper.toDto(customerEntity);
//         List<LoyaltyPointDto> loyaltyPointDto = loyaltyPointMapper.toDtos(list);
//         customerDto.setLoyaltyPointDtos(loyaltyPointDto);
//         return customerDto;
//     }
// }
