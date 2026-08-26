package com.service.payment.invoice.mapper;

import org.mapstruct.Mapper;

import com.service.payment.invoice.entity.InvoiceEntity;
import com.service.payment.invoice.response.InvoiceDto;

@Mapper(componentModel = "spring")
public interface InvocieMapper {
    public InvoiceDto toDto(InvoiceEntity entity);
}
