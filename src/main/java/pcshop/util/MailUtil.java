package pcshop.util;

public class MailUtil {

    public static boolean sendOrderConfirmation(String toEmail, String customerName, int orderId, double totalAmount) {
        if (toEmail == null || toEmail.isBlank()) {
            return false;
        }
        System.out.println("=== [MAIL LOG] XÁC NHẬN ĐƠN HÀNG ===");
        System.out.println("To: " + toEmail);
        System.out.println("Khách hàng: " + customerName);
        System.out.println("Mã đơn hàng: #" + orderId);
        System.out.printf("Tổng thanh toán: %,.0f đ%n", totalAmount);
        System.out.println("====================================");
        return true;
    }
}
