package com.service.payment.invoice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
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
import com.service.payment.momo.dto.MoMoPaymentResponse;
import com.service.payment.momo.service.MoMoService;
import com.service.payment.transaction.entity.TransactionEntity;
import com.service.payment.transaction.request.TransactionCreateRequest;
import com.service.payment.transaction.service.TransactionService;
import com.service.payment.vietqr.VietQrService;
import com.service.payment.vnpay.service.VNPayService;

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
    private final VNPayService vnPayService;
    private final MoMoService moMoService;
    private final InvoiceAssembler invoiceAssembler;

    @Transactional // một invoice gồm nhiều order
    public InvoiceDto create(InvoiceCreateRequest request, String method) {
        try {
            if (request.getLOrderDtos() == null || request.getLOrderDtos().size() == 0)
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
                return false;

            // Đã xác nhận trước đó: trả về true, không phát lại event.
            if ("PAID".equals(entity.getStatus())) {
                return true;
            }

            entity.setStatus("PAID");
            repository.save(entity);

            TransactionCreateRequest tCreateRequest = TransactionCreateRequest.builder()
                    .customerName(entity.getCustomerName())
                    .customerPhone(entity.getCustomerPhone())
                    .method("CASH")
                    .provider("CASH")
                    .invoiceId(entity.getId())
                    .totalPrice(entity.getTotalPrice())
                    .build();
            transactionService.createPaid(tCreateRequest);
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

    /**
     * Tạo hóa đơn online + transaction PENDING. Hóa đơn chỉ chuyển PAID khi webhook
     * IPN được xác thực thành công bởi {@code PaymentWebhookService}.
     *
     * @param provider       VIETQR | VNPAY | MOMO
     * @param idempotencyKey khóa chống tạo giao dịch trùng (header X-Idempotency-Key)
     */
    @Transactional
    public Map<String, Object> processOnline(InvoiceCreateRequest request, String provider,
            String idempotencyKey, String ipAddr) {
        String normalizedProvider = provider == null || provider.isBlank() ? "VIETQR"
                : provider.toUpperCase();

        // Idempotency: nếu key đã được dùng, trả lại giao dịch cũ thay vì tạo
        // invoice/transaction mới (tránh charge trùng).
        TransactionEntity existingTransaction = transactionService.findByIdempotencyKey(idempotencyKey);
        if (existingTransaction != null) {
            InvoiceEntity existingInvoice = findById(existingTransaction.getInvoiceId());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            if (existingInvoice != null) {
                result.put("invoice", invoiceAssembler.toDto(existingInvoice,
                        invoiceDetailService.findByIdInvoiceId(existingInvoice.getId())));
            }
            result.put("referenceCode", existingTransaction.getReferenceCode());
            result.put("provider", existingTransaction.getProvider());
            if ("VNPAY".equals(existingTransaction.getProvider())) {
                result.put("paymentUrl", vnPayService.createPaymentUrl(existingTransaction,
                        "Thanh toan hoa don " + existingTransaction.getInvoiceId(), ipAddr));
            }
            result.put("message", "Yêu cầu trùng idempotency key, trả lại giao dịch đã tạo trước đó.");
            return result;
        }

        InvoiceDto entity = create(request, normalizedProvider);
        if (entity == null) {
            throw new RuntimeException("Danh sách đơn món rỗng");
        }

        TransactionCreateRequest tCreateRequest = TransactionCreateRequest.builder()
                .customerName(entity.getCustomerName())
                .customerPhone(entity.getCustomerPhone())
                .method(normalizedProvider)
                .provider(normalizedProvider)
                .invoiceId(entity.getId())
                .totalPrice(entity.getTotalPrice())
                .idempotencyKey(idempotencyKey)
                .build();
        TransactionEntity transactionEntity = transactionService.create(tCreateRequest);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("invoice", entity);
        result.put("referenceCode", transactionEntity.getReferenceCode());
        result.put("provider", normalizedProvider);

        switch (normalizedProvider) {
            case "VNPAY" -> {
                String paymentUrl = vnPayService.createPaymentUrl(transactionEntity,
                        "Thanh toan hoa don " + entity.getId(), ipAddr);
                result.put("paymentUrl", paymentUrl);
                result.put("message", "Vui lòng mở paymentUrl để thanh toán qua VNPAY.");
            }
            case "MOMO" -> {
                MoMoPaymentResponse momo = moMoService.createPayment(transactionEntity,
                        "Thanh toan hoa don " + entity.getId());
                result.put("paymentUrl", momo.getPayUrl());
                result.put("deeplink", momo.getDeeplink());
                result.put("qrCodeUrl", momo.getQrCodeUrl());
                result.put("message", "Vui lòng mở paymentUrl/deeplink để thanh toán qua MoMo.");
            }
            default -> {
                String qrImageUrl = vietQrService.generateVietQrUrl(transactionEntity.getTotalPrice(),
                        transactionEntity.getReferenceCode());
                result.put("qrImageUrl", qrImageUrl);
                result.put("message",
                        "Vui lòng quét mã QR để thực hiện thanh toán chuyển khoản ngân hàng.");
            }
        }
        return result;
    }

    public void sendEventSuccessPayment(Long invoiceId) {
        List<InvoiceDetailEntity> list = invoiceDetailService.findByIdInvoiceId(invoiceId);
        List<Long> orderIds = list.stream()
                .map(detail -> detail.getId().getOrderId())
                .toList();

        InvoiceEntity entity = repository.findById(invoiceId).orElse(null);
        if (entity == null) {
            return;
        }
        PaymentSuccessEvent event = PaymentSuccessEvent.builder()
                .orderIds(orderIds)
                .tableId(entity.getTableId())
                .customerPhone(entity.getCustomerPhone())
                .customerName(entity.getCustomerName())
                .totalPrice(entity.getTotalPrice())
                .totalOrderItem(orderIds.size())
                .invoiceId(String.valueOf(entity.getId()))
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
