package com.service.customer.customer.mapper;

import org.mapstruct.Mapper;

import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.response.dto.CustomerDto;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    CustomerDto toDto(CustomerEntity entity);

}
