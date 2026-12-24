package pcshop.util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class MailUtil {

    // Cấu hình tài khoản Gmail gửi đi (BẮT BUỘC dùng Mật khẩu ứng dụng - App Password 16 ký tự)
    private static final String FROM_EMAIL = "your-shop-email@gmail.com";
    private static final String APP_PASSWORD = "xxxx xxxx xxxx xxxx";

    /**
     * Gửi email xác nhận đặt hàng thành công (dùng Jakarta Mail / SMTP theo chuẩn Murach C14)
     */
    public static void sendMail(String to, String subject, String body, boolean isHtml)
            throws MessagingException {

        // 1. Lấy đối tượng Session với cấu hình SMTP
        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

        // 2. Tạo đối tượng Message (MimeMessage)
        MimeMessage message = new MimeMessage(session);
        message.setSubject(subject, "UTF-8");
        if (isHtml) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body, "UTF-8");
        }

        // 3. Đặt địa chỉ người gửi và người nhận
        Address fromAddress = new InternetAddress(FROM_EMAIL);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        // 4. Gửi email thông qua Transport
        Transport.send(message);
    }

    /**
     * Hàm tiện ích được OrderService gọi sau khi lưu đơn hàng thành công
     */
    public static void sendOrderConfirmation(String toEmail, String receiverName, int orderId, double totalAmount) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            return;
        }

        String subject = "[PCShop] Xác nhận đơn hàng #" + orderId;
        String formattedTotal = String.format("%,.0f", totalAmount);

        String body = "<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #1e293b;'>"
                + "<h2 style='color: #2563eb;'>Cảm ơn bạn đã đặt hàng tại PCShop!</h2>"
                + "<p>Xin chào <strong>" + receiverName + "</strong>,</p>"
                + "<p>Đơn hàng <strong>#" + orderId + "</strong> của bạn đã được tiếp nhận và đang xử lý.</p>"
                + "<p><strong>Tổng thanh toán:</strong> <span style='color: #dc2626; font-size: 16px;'>"
                + formattedTotal + " ₫</span></p>"
                + "<p>Chúng tôi sẽ sớm liên hệ để xác nhận giao hàng.</p>"
                + "<hr style='border: none; border-top: 1px solid #e2e8f0; margin: 16px 0;'/>"
                + "<p style='font-size: 12px; color: #64748b;'>PCShop — Hệ thống linh kiện máy tính &amp; Build PC chính hãng.</p>"
                + "</div>";

        try {
            sendMail(toEmail, subject, body, true);
            System.out.println("Đã gửi email xác nhận đơn hàng #" + orderId + " tới: " + toEmail);
        } catch (MessagingException e) {
            // Không ném lỗi để tránh làm rollback đơn hàng đã lưu thành công
            System.err.println("Lỗi gửi email xác nhận đơn hàng #" + orderId + ": " + e.getMessage());
        }
    }

    /**
     * Gửi mã OTP đặt lại mật khẩu
     * @return true nếu gửi thành công, false nếu lỗi cấu hình SMTP / mạng
     */
    public static boolean sendPasswordResetCode(String toEmail, String fullName, String otpCode) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            return false;
        }

        String safeName = fullName == null ? "" : fullName
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        String subject = "[PCShop] Mã xác nhận đặt lại mật khẩu";
        String body = "<div style='font-family: Arial, sans-serif; line-height: 1.6; color: #1e293b;'>"
                + "<h2 style='color: #2563eb;'>Yêu cầu đặt lại mật khẩu</h2>"
                + "<p>Xin chào <strong>" + safeName + "</strong>,</p>"
                + "<p>Mã xác nhận đặt lại mật khẩu của bạn là:</p>"
                + "<p style='font-size: 24px; font-weight: bold; letter-spacing: 6px; color: #0f172a; "
                + "background: #f1f5f9; display: inline-block; padding: 10px 18px; border-radius: 8px;'>"
                + otpCode + "</p>"
                + "<p>Mã có hiệu lực trong <strong>10 phút</strong>. Nếu bạn không yêu cầu, hãy bỏ qua email này.</p>"
                + "<hr style='border: none; border-top: 1px solid #e2e8f0; margin: 16px 0;'/>"
                + "<p style='font-size: 12px; color: #64748b;'>PCShop — Hệ thống linh kiện máy tính &amp; Build PC chính hãng.</p>"
                + "</div>";

        try {
            sendMail(toEmail, subject, body, true);
            System.out.println("Đã gửi mã đặt lại mật khẩu tới: " + toEmail);
            return true;
        } catch (MessagingException e) {
            System.err.println("Lỗi gửi email đặt lại mật khẩu tới " + toEmail + ": " + e.getMessage());
            return false;
        }
    }
}