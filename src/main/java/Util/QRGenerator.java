package Util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Digital Transformation: Instant QR Payment Generator.
 * Integrates with VietQR standard for seamless guest check-out.
 */
public class QRGenerator {
    
    // Bank BIN for Gia Minh Hotel (Example: Vietcombank 970436)
    private static final String HOTEL_BANK_BIN = "970436";
    private static final String HOTEL_ACCOUNT = "1234567890";
    private static final String HOTEL_NAME = "KHACH SAN GIA MINH";

    public static String getPaymentQR(String invoiceId, double amount) {
        try {
            String memo = URLEncoder.encode("Thanh toan HD " + invoiceId, StandardCharsets.UTF_8);
            return String.format("https://img.vietqr.io/image/%s-%s-compact2.png?amount=%.0f&addInfo=%s&accountName=%s",
                HOTEL_BANK_BIN, HOTEL_ACCOUNT, amount, memo, URLEncoder.encode(HOTEL_NAME, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return "";
        }
    }
}
