package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.user.Admin;
import pcshop.business.user.User;
import pcshop.service.AuthService;
import pcshop.util.CookieUtil;

import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/logout", "/register", "/forgot-password"})
public class AuthServlet extends HttpServlet {

    private static final String REMEMBER_EMAIL_COOKIE = "rememberEmail";
    private static final int COOKIE_MAX_AGE_7_DAYS = 7 * 24 * 60 * 60;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();
        switch (path) {
            case "/logout" -> handleLogout(req, resp);
            case "/register" -> showRegister(req, resp);
            case "/forgot-password" -> req.getRequestDispatcher("/forgot_password.jsp").forward(req, resp);
            default -> showLogin(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        switch (path) {
            case "/logout" -> handleLogout(req, resp);
            case "/register" -> handleRegister(req, resp);
            case "/forgot-password" -> handleForgotPassword(req, resp);
            default -> handleLogin(req, resp);
        }
    }

    private void showLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser != null) {
            redirectByRole(currentUser, req, resp);
            return;
        }

        String rememberedEmail = CookieUtil.getCookieValue(req, REMEMBER_EMAIL_COOKIE);
        if (rememberedEmail != null && !rememberedEmail.isBlank()) {
            req.setAttribute("email", rememberedEmail);
            req.setAttribute("rememberMe", true);
        }

        if ("true".equals(req.getParameter("resetSuccess"))) {
            req.setAttribute("success", "Đặt lại mật khẩu thành công. Vui lòng đăng nhập bằng mật khẩu mới.");
        } else if ("true".equals(req.getParameter("registerSuccess"))) {
            req.setAttribute("success", "Tạo tài khoản thành công. Vui lòng đăng nhập.");
        }

        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    private void showRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser != null) {
            redirectByRole(currentUser, req, resp);
            return;
        }

        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.register(fullName, email, phone, password, confirmPassword);
            resp.sendRedirect(req.getContextPath() + "/login?registerSuccess=true");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("fullName", fullName != null ? fullName.trim() : "");
            req.setAttribute("email", email != null ? email.trim() : "");
            req.setAttribute("phone", phone != null ? phone.trim() : "");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        boolean rememberMe = "on".equals(req.getParameter("rememberMe"))
                || "true".equals(req.getParameter("rememberMe"));

        try {
            User user = authService.login(email, password);

            if (rememberMe) {
                CookieUtil.addCookie(resp, REMEMBER_EMAIL_COOKIE, user.getEmail(), COOKIE_MAX_AGE_7_DAYS);
            } else {
                CookieUtil.deleteCookie(resp, REMEMBER_EMAIL_COOKIE);
            }

            // Giữ lại giỏ hàng trong session hiện tại nhưng đổi session ID để an toàn
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            session.setAttribute("user", user);

            redirectByRole(user, req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email != null ? email.trim() : "");
            req.setAttribute("rememberMe", rememberMe);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }

    private void handleForgotPassword(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        String email = req.getParameter("email");

        if ("resetPassword".equals(action)) {
            String otpCode = req.getParameter("otpCode");
            String newPassword = req.getParameter("newPassword");
            String confirmPassword = req.getParameter("confirmPassword");

            try {
                authService.resetPassword(email, otpCode, newPassword, confirmPassword);
                resp.sendRedirect(req.getContextPath() + "/login?resetSuccess=true");
            } catch (IllegalArgumentException e) {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("email", email != null ? email.trim() : "");
                req.setAttribute("step", "reset");
                req.getRequestDispatcher("/forgot_password.jsp").forward(req, resp);
            }
            return;
        }

        // Mặc định: bước 1 gửi mã OTP qua email
        try {
            boolean sent = authService.requestPasswordReset(email);
            req.setAttribute("email", email != null ? email.trim() : "");
            if (sent) {
                req.setAttribute("step", "reset");
                req.setAttribute("success",
                        "Đã gửi mã xác nhận 6 chữ số tới email của bạn. Mã có hiệu lực trong 10 phút.");
            } else {
                req.setAttribute("error",
                        "Không thể gửi email xác nhận. Vui lòng kiểm tra cấu hình SMTP trong MailUtil.java.");
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email != null ? email.trim() : "");
        }

        req.getRequestDispatcher("/forgot_password.jsp").forward(req, resp);
    }

    private void redirectByRole(User user, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        if (user instanceof Admin) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        }
    }
}
