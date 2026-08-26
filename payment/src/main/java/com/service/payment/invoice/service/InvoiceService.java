package com.service.payment.invoice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.service.payment.invoice.assembler.InvoiceAssembler;
import com.service.payment.invoice.entity.InvoiceEntity;
import com.service.payment.invoice.repository.InvoiceRepository;
import com.service.payment.invoice.request.InvoiceCreateRequest;
import com.service.payment.invoice.response.InvoiceDto;
import com.service.payment.invoice_detail.entity.InvoiceDetailEntity;
import com.service.payment.invoice_detail.entity.InvoiceDetailId;
import com.service.payment.invoice_detail.service.InvoiceDetailService;
import com.service.payment.kafka.send.PaymentSuccessEvent;
import com.service.payment.kafka.service.ProducerService;
import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.transaction.request.TransactionCreateRequest;
import com.service.payment.transaction.service.TransactionService;
import com.service.payment.vietqr.VietQrService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {
    private final InvoiceRepository repository;
    private final InvoiceDetailService invoiceDetailService;
    private final ProducerService producerService;
    private final TransactionService transactionService;
    private final VietQrService vietQrService;
    private final InvoiceAssembler invoiceAssembler;

    @Transactional // một invoice gồm nhiều order
    public InvoiceDto create(InvoiceCreateRequest request, String method) {
        try {
            if (request.getLOrderDtos().size() == 0)
                return null;

            InvoiceEntity entity = InvoiceEntity.builder()
                    .tableId(request.getLOrderDtos().get(0).getTableId())
                    .floorId(request.getLOrderDtos().get(0).getFloorId())
                    .restaurantId(request.getLOrderDtos().get(0).getRestaurantId())
                    .method(method)
                    .customerName(request.getLOrderDtos().get(0).getCustomerName())
                    .customerPhone(request.getLOrderDtos().get(0).getCustomerPhone())
                    .status("UNPAID")
                    .totalPrice(request.getLOrderDtos().stream()
                            .map(order -> order.getTotalPrice())
                            .reduce(BigDecimal.ZERO, (total, price) -> total.add(price)))
                    .build();
            InvoiceEntity newEntity = repository.save(entity);

            List<InvoiceDetailEntity> lDetailEntities = request.getLOrderDtos().stream()
                    .map(order -> {
                        InvoiceDetailId id = new InvoiceDetailId(newEntity.getId(), order.getId());
                        return InvoiceDetailEntity.builder()
                                .id(id)
                                .price(order.getTotalPrice())
                                .build();
                    })
                    .toList();
            invoiceDetailService.createAll(lDetailEntities);

            return invoiceAssembler.toDto(newEntity, lDetailEntities);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // method xác nhận dành cho việc thanh toán bằng tiền mặt
    @Transactional
    public Boolean confirmPaidDirect(Long id) {
        try {
            InvoiceEntity entity = repository.findById(id).orElse(null);
            if (entity == null)
                return true;

            entity.setStatus("PAID");
            repository.save(entity);

            TransactionCreateRequest tCreateRequest = TransactionCreateRequest.builder()
                    .customerName(entity.getCustomerName())
                    .customerPhone(entity.getCustomerPhone())
                    .method("CASH")
                    .invoiceId(entity.getId())
                    .totalPrice(entity.getTotalPrice())
                    .build();
            transactionService.create(tCreateRequest);
            sendEventSuccessPayment(id);

            return true;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

    }

    public InvoiceEntity update(InvoiceEntity entity) {
        return repository.save(entity);
    }

    public InvoiceEntity findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public InvoiceDto processDirect(InvoiceCreateRequest request) {
        return create(request, "CASH");
    }

    public Map<?, ?> processOnline(InvoiceCreateRequest request) {
        InvoiceDto entity = create(request, "ONLINE");
        TransactionCreateRequest tCreateRequest = TransactionCreateRequest.builder()
                .customerName(entity.getCustomerName())
                .customerPhone(entity.getCustomerPhone())
                .method("ONLINE")
                .invoiceId(entity.getId())
                .totalPrice(entity.getTotalPrice())
                .build();
        TransactionEntity transactionEntity = transactionService.create(tCreateRequest);

        InvoiceEntity invoiceEntity = findById(entity.getId());
        invoiceEntity.setStatus("PAID");
        update(invoiceEntity);

        sendEventSuccessPayment(entity.getId());

        String qrImageUrl = vietQrService.generateVietQrUrl(transactionEntity.getTotalPrice(),
                transactionEntity.getReferenceCode());

        return Map.of(
                "success", true,
                "invoice", entity,
                "referenceCode", transactionEntity.getReferenceCode(),
                "qrImageUrl", qrImageUrl,
                "message", "Vui lòng quét mã QR để thực hiện thanh toán chuyển khoản ngân hàng.");
    }

    public void sendEventSuccessPayment(Long invoiceId) {
        List<InvoiceDetailEntity> list = invoiceDetailService.findByIdInvoiceId(invoiceId);
        List<Long> orderIds = list.stream()
                .map(detail -> detail.getId().getOrderId())
                .toList();

        InvoiceEntity entity = repository.findById(invoiceId).orElse(null);
        PaymentSuccessEvent event = PaymentSuccessEvent.builder()
                .orderIds(orderIds)
                .tableId(entity.getTableId())
                .build();
        producerService.send(event);
    }

    public List<InvoiceDto> findByCustomerPhone(String phone) {
        List<InvoiceEntity> lEntities = repository.findByCustomerPhone(phone);
        if (lEntities.size() == 0) {
            return null;
        }
        List<InvoiceDto> lDtos = lEntities.stream()
                .map(entity -> {
                    List<InvoiceDetailEntity> lDetailEntities = invoiceDetailService.findByIdInvoiceId(entity.getId());
                    return invoiceAssembler.toDto(entity, lDetailEntities);
                })
                .collect(Collectors.toList());
        return lDtos;
    }

    public Boolean delete(Long invoiceId) {
        InvoiceEntity entity = findById(invoiceId);
        if (entity == null)
            return false;
        if (entity.getStatus().equals("PAID")) {
            throw new RuntimeException("Hóa đơn đã thanh toán không thể xóa");
        }
        repository.delete(entity);
        return true;
    }

    public List<InvoiceDto> findAllDto() {
        List<InvoiceEntity> invoiceEntities = repository.findAll();
        List<InvoiceDto> invoiceDtos = new ArrayList<>();
        for (InvoiceEntity entity : invoiceEntities) {
            List<InvoiceDetailEntity> invoiceDetailEntities = invoiceDetailService.findByIdInvoiceId(entity.getId());
            invoiceDtos.add(invoiceAssembler.toDto(entity, invoiceDetailEntities));
        }
        return invoiceDtos;
    }
}
