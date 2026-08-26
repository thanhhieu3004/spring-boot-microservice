package com.service.customer.customer.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.service.customer.customer.entity.CustomerEntity;
import com.service.customer.customer.repository.CustomerRepository;
import com.service.customer.customer.request.CustomerCreateRequest;
import com.service.customer.customer.request.CustomerUpdateRequest;
import com.service.customer.kafka.receive.PaymentConfirmedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerEntity create(CustomerCreateRequest request){
        try {
            CustomerEntity entity = CustomerEntity.builder()
                                            .fullName(request.getFullName())
                                            .phone(request.getPhone())
                                            .status("ACTIVE")
                                            .build();
            return customerRepository.save(entity);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public CustomerEntity update(Long id, CustomerUpdateRequest request){
        try {
            CustomerEntity entity = findById(id);
            entity.setFullName(request.getFullName());
            return customerRepository.save(entity);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<CustomerEntity> findAll(){
        return customerRepository.findAll();
    }

    public CustomerEntity findById(Long id){
        return customerRepository.findById(id).orElse(null);
    }

    public CustomerEntity block(Long id){
        CustomerEntity entity = findById(id);
        if(entity != null ){
            entity.setStatus("INACTIVE");
            return customerRepository.save(entity);
        }
        return entity;
    }

    public CustomerEntity unblock(Long id){
        CustomerEntity entity = findById(id);
        if(entity != null ){
            entity.setStatus("ACTIVE");
            return customerRepository.save(entity);
        }
        return entity;
    }

    public CustomerEntity findByPhone(String phone){
        return customerRepository.findByPhone(phone);
    }
}
