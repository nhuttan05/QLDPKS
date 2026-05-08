package Util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dịch vụ gửi email qua SMTP Gmail.
 *
 * Cải tiến:
 * - Credentials đọc từ email.properties — KHÔNG hardcode trong source
 * - Tách buildAndSend() làm phương thức chung, tái sử dụng giữa sendOtp & sendNewPassword
 * - Cache Session (chỉ tạo 1 lần) để tiết kiệm tài nguyên
 * - debug mode đọc từ file properties (false khi production)
 */
public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());
    private static final String EMAIL_PROPS_FILE = "/email.properties";

    // ── Cấu hình đọc từ email.properties ────────────────────────
    private final String senderEmail;
    private final String senderPassword;
    private final String smtpHost;
    private final String smtpPort;
    private final boolean debugMode;

    /** Session được cache — chỉ tạo 1 lần cho toàn bộ vòng đời service */
    private Session cachedSession;

    public EmailService() {
        Properties props = loadEmailProperties();
        this.senderEmail    = props.getProperty("mail.sender.email",    "");
        this.senderPassword = props.getProperty("mail.sender.password", "");
        this.smtpHost       = props.getProperty("mail.smtp.host",       "smtp.gmail.com");
        this.smtpPort       = props.getProperty("mail.smtp.port",       "587");
        this.debugMode      = Boolean.parseBoolean(props.getProperty("mail.debug", "false"));
    }

    // ── Load file cấu hình email ─────────────────────────────────
    private Properties loadEmailProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream(EMAIL_PROPS_FILE)) {
            if (in != null) {
                props.load(in);
                LOGGER.info("Đã nạp cấu hình email từ " + EMAIL_PROPS_FILE);
            } else {
                LOGGER.warning("Không tìm thấy '" + EMAIL_PROPS_FILE + "'. Email sẽ không hoạt động.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi đọc file cấu hình email.", e);
        }
        return props;
    }

    // ── Lấy Session (tạo 1 lần, tái sử dụng) ────────────────────
    private Session getSession() {
        if (cachedSession == null) {
            Properties smtpProps = new Properties();
            smtpProps.put("mail.smtp.host",            smtpHost);
            smtpProps.put("mail.smtp.port",            smtpPort);
            smtpProps.put("mail.smtp.auth",            "true");
            smtpProps.put("mail.smtp.starttls.enable", "true");
            smtpProps.put("mail.smtp.ssl.trust",       smtpHost);
            smtpProps.put("mail.smtp.ssl.protocols",   "TLSv1.2");

            cachedSession = Session.getInstance(smtpProps, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });
            cachedSession.setDebug(debugMode);
        }
        return cachedSession;
    }

    // ── Gửi email (dùng chung cho mọi loại email) ─────────────────
    private boolean buildAndSend(String recipientEmail, String subject, String htmlContent) {
        if (senderEmail.isEmpty() || senderPassword.isEmpty()) {
            LOGGER.severe("Chưa cấu hình email/password trong email.properties!");
            return false;
        }
        try {
            MimeMessage message = new MimeMessage(getSession());
            message.setFrom(new InternetAddress(senderEmail));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            message.setSubject(subject, "UTF-8");
            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            LOGGER.info("Gửi email thành công tới: " + recipientEmail + " | Tiêu đề: " + subject);
            return true;
        } catch (AuthenticationFailedException e) {
            LOGGER.severe("Lỗi xác thực Gmail! Kiểm tra email và App Password trong email.properties.");
            return false;
        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi gửi email tới " + recipientEmail, e);
            return false;
        }
    }

    // ── API công khai ────────────────────────────────────────────

    /** Gửi email chứa mã OTP khôi phục mật khẩu. */
    public boolean sendOtpEmail(String recipientEmail, String otp) {
        String subject = "[Khách Sạn Gia Minh] Mã OTP khôi phục mật khẩu";
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.8;max-width:500px;'>"
            + "<h2 style='color:#00B365;'>Khôi phục mật khẩu</h2>"
            + "<p>Xin chào,</p>"
            + "<p>Chúng tôi nhận được yêu cầu khôi phục mật khẩu cho tài khoản liên kết với email này.</p>"
            + "<p>Vui lòng sử dụng mã OTP bên dưới. Mã chỉ có hiệu lực trong <strong>5 phút</strong>:</p>"
            + "<p style='font-size:28px;font-weight:bold;color:#00B365;letter-spacing:6px;'>" + otp + "</p>"
            + "<p>Nếu bạn không yêu cầu, vui lòng bỏ qua email này.</p>"
            + "<p>Trân trọng,<br/><strong>Đội ngũ Khách Sạn Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }

    /** Gửi email thông báo mật khẩu mới sau khi đặt lại thành công. */
    public boolean sendNewPasswordEmail(String recipientEmail, String newPassword) {
        String subject = "[Khách Sạn Gia Minh] Mật khẩu mới của bạn";
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.8;max-width:500px;'>"
            + "<h2 style='color:#00B365;'>Đặt lại mật khẩu thành công</h2>"
            + "<p>Xin chào,</p>"
            + "<p>Mật khẩu tài khoản của bạn đã được đặt lại thành công.</p>"
            + "<p>Mật khẩu mới:</p>"
            + "<p style='font-size:18px;font-weight:bold;background:#f0f0f0;padding:10px;"
            +    "border-radius:6px;display:inline-block;'>" + newPassword + "</p>"
            + "<p>Vui lòng đăng nhập và <strong>đổi mật khẩu ngay</strong> để đảm bảo an toàn.</p>"
            + "<p>Nếu bạn không thực hiện yêu cầu này, hãy liên hệ bộ phận hỗ trợ ngay lập tức.</p>"
            + "<p>Trân trọng,<br/><strong>Đội ngũ Khách Sạn Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }

    /** Gửi hóa đơn điện tử cho khách hàng. */
    public boolean sendInvoiceEmail(String recipientEmail, String customerName, String invoiceId, String htmlInvoiceContent) {
        String subject = "[Khách Sạn Gia Minh] Hóa đơn điện tử #" + invoiceId;
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.6;color:#333;'>"
            + "<h2 style='color:#00B365;'>Cảm ơn quý khách " + customerName + "!</h2>"
            + "<p>Chúng tôi xin gửi tới quý khách hóa đơn điện tử cho kỳ lưu trú vừa qua.</p>"
            + "<hr style='border:1px solid #eee;'/>"
            + htmlInvoiceContent
            + "<hr style='border:1px solid #eee;'/>"
            + "<p>Mọi thắc mắc vui lòng liên hệ hotline: <strong>1900-1234</strong>.</p>"
            + "<p>Trân trọng,<br/><strong>Khách Sạn Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }
}