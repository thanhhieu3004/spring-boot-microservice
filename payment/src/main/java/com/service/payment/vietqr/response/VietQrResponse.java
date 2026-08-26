package com.service.payment.vietqr.response;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class VietQrResponse {
    private String code;
    private String desc;
    private Data data;

    @Getter @Setter
    public static class Data {
        private String qrCode; // Mã chuỗi raw dạng text
        private String qrDataURL; // Đường dẫn ảnh QR dạng Base64 hoặc Link ảnh để chèn vào thẻ <img src="...">
    }
}
