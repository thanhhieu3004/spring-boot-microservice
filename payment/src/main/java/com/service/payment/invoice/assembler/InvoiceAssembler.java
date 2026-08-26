package com.service.payment.invoice.assembler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.service.payment.invoice.entity.InvoiceEntity;
import com.service.payment.invoice.mapper.InvocieMapper;
import com.service.payment.invoice.response.InvoiceDto;
import com.service.payment.invoice_detail.entity.InvoiceDetailEntity;
import com.service.payment.invoice_detail.mapper.InvocieDetailMapper;
import com.service.payment.invoice_detail.response.InvoiceDetailDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InvoiceAssembler {
    private final InvocieMapper invocieMapper;
    private final InvocieDetailMapper invocieDetailMapper;

    public InvoiceDto toDto(InvoiceEntity invoiceEntity, List<InvoiceDetailEntity> lDetailEntities){
        InvoiceDto invoiceDto = invocieMapper.toDto(invoiceEntity);
        List<InvoiceDetailDto> lDetailDtos = invocieDetailMapper.toDtos(lDetailEntities);
        invoiceDto.setLDetailDtos(lDetailDtos);
        return invoiceDto;
    }
}
