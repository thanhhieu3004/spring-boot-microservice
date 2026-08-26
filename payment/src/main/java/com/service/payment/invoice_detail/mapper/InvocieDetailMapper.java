package com.service.payment.invoice_detail.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.service.payment.invoice_detail.entity.InvoiceDetailEntity;
import com.service.payment.invoice_detail.response.InvoiceDetailDto;

@Mapper(componentModel = "spring")
public interface InvocieDetailMapper {
    @Mapping(target = "invoiceId", source = "id.invoiceId")
    @Mapping(target = "orderId", source = "id.orderId")
    public InvoiceDetailDto toDto(InvoiceDetailEntity entity);

    public List<InvoiceDetailDto> toDtos(List<InvoiceDetailEntity> entities);
}
