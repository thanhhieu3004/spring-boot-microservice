// package com.service.payment.payment_webhook.request;

// import java.util.List;

// import lombok.Data;
// import lombok.Getter;
// import lombok.Setter;

// @Data
// public class BankWebhookDto {
//     private String error;
//     private List<TransactionData> data;

//     @Getter @Setter
//     public static class TransactionData {
//         private Double amount;          // Số tiền khách chuyển
//         private String description;     // Nội dung chuyển khoản (Chính là reference_code)
//         private String transactionId;   // Mã giao dịch của ngân hàng (ví dụ: FT2611...)
//     }
// }
