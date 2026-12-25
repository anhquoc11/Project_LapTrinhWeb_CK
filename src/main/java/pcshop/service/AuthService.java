package pcshop.service;

import pcshop.business.user.Customer;
import pcshop.business.user.PasswordResetToken;
import pcshop.business.user.User;
import pcshop.dao.PasswordResetTokenDAO;
import pcshop.dao.UserDAO;
import pcshop.util.MailUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Date;
import java.util.HexFormat;

public class AuthService {

    private static final long OTP_EXPIRE_MS = 10L * 60L * 1000L; // 10 phút
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserDAO userDAO = new UserDAO();
    private final PasswordResetTokenDAO tokenDAO = new PasswordResetTokenDAO();

    public User login(String email, String password) throws IllegalArgumentException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ email và mật khẩu.");
        }

        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không đúng.");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }

        if (!verifyPassword(password, user.getPassword())) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không đúng.");
        }

        return user;
    }

    public Customer register(String fullName, String email, String phone, String password, String confirmPassword)
            throws IllegalArgumentException {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên.");
        }
        if (email == null || email.isBlank() || !email.trim().matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        }
        String trimmedPhone = (phone != null) ? phone.trim() : "";
        if (!trimmedPhone.isEmpty() && !trimmedPhone.matches("^[0-9+\\-\\s]{8,15}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email này đã được sử dụng.");
        }

        Customer customer = new Customer();
        customer.setFullName(fullName.trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(trimmedPhone.isEmpty() ? null : trimmedPhone);
        customer.setPassword(hashPassword(password));
        customer.setActive(true);
        customer.setTotalSpent(0.0);
        customer.setRegisteredAt(new Date());

        userDAO.save(customer);
        return customer;
    }

    /**
     * Tạo mã OTP 6 chữ số lưu qua JPA và gửi về email người dùng.
     * @return true nếu gửi email thành công, false nếu lỗi SMTP
     */
    public boolean requestPasswordReset(String email) throws IllegalArgumentException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ email.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userDAO.findByEmail(normalizedEmail);
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản với email này.");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản của bạn đã bị khóa, không thể đặt lại mật khẩu.");
        }

        // Vô hiệu hóa các mã cũ chưa sử dụng
        tokenDAO.invalidateByEmail(normalizedEmail);

        String otpCode = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));

        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(user.getId());
        token.setEmail(user.getEmail());
        token.setOtpCode(otpCode);
        token.setExpiresAt(new Date(System.currentTimeMillis() + OTP_EXPIRE_MS));
        token.setUsed(false);
        tokenDAO.save(token);

        return MailUtil.sendPasswordResetCode(user.getEmail(), user.getFullName(), otpCode);
    }

    public void resetPassword(String email, String otpCode, String newPassword, String confirmPassword)
            throws IllegalArgumentException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ email.");
        }
        if (otpCode == null || otpCode.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã xác nhận OTP.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }

        PasswordResetToken token = tokenDAO.findValidToken(email.trim(), otpCode.trim());
        if (token == null) {
            throw new IllegalArgumentException("Mã xác nhận không đúng hoặc đã hết hạn.");
        }

        String hashedPassword = hashPassword(newPassword);
        userDAO.updatePassword(token.getUserId(), hashedPassword);
        tokenDAO.markUsed(token.getId());
    }

    public User updateProfile(int userId, String fullName, String phone) throws IllegalArgumentException {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên.");
        }
        String trimmedPhone = (phone != null) ? phone.trim() : "";
        if (!trimmedPhone.isEmpty() && !trimmedPhone.matches("^[0-9+\\-\\s]{8,15}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }

        User updated = userDAO.updateProfile(
                userId,
                fullName.trim(),
                trimmedPhone.isEmpty() ? null : trimmedPhone
        );
        if (updated == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }
        return updated;
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword)
            throws IllegalArgumentException {
        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }

        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }
        if (!verifyPassword(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }

        userDAO.updatePassword(userId, hashPassword(newPassword));
    }

    public String hashPassword(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Không thể mã hóa mật khẩu.", e);
        }
    }

    private boolean verifyPassword(String rawPassword, String storedPassword) {
        if (storedPassword == null || storedPassword.isEmpty()) {
            return false;
        }
        // So sánh SHA-256 (mật khẩu đã mã hóa)
        byte[] hashedBytes = hashPassword(rawPassword).getBytes(StandardCharsets.UTF_8);
        byte[] storedBytes = storedPassword.getBytes(StandardCharsets.UTF_8);
        if (storedPassword.length() == 64 && storedPassword.matches("[0-9a-fA-F]{64}")) {
            return MessageDigest.isEqual(hashedBytes, storedPassword.toLowerCase().getBytes(StandardCharsets.UTF_8));
        }
        // Tương thích dữ liệu tài khoản mẫu lưu mật khẩu thường trong DB
        byte[] rawBytes = rawPassword.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(rawBytes, storedBytes);
    }
}
