package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.user.Admin;
import pcshop.business.user.Customer;
import pcshop.business.user.User;
import pcshop.dao.OrderDAO;
import pcshop.dao.UserDAO;
import pcshop.service.AuthService;

import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        setNoCacheHeaders(resp);
        User currentUser = getLoggedInFreshUser(req, resp);
        if (currentUser == null) {
            return;
        }

        loadProfileData(req, currentUser);
        req.getRequestDispatcher("/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        setNoCacheHeaders(resp);

        User currentUser = getLoggedInFreshUser(req, resp);
        if (currentUser == null) {
            return;
        }

        String action = req.getParameter("action");
        if ("changePassword".equals(action)) {
            handleChangePassword(req, currentUser);
        } else {
            currentUser = handleUpdateProfile(req, currentUser);
        }

        loadProfileData(req, currentUser);
        req.getRequestDispatcher("/profile.jsp").forward(req, resp);
    }

    private User handleUpdateProfile(HttpServletRequest req, User currentUser) {
        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");

        try {
            User updated = authService.updateProfile(currentUser.getId(), fullName, phone);
            req.getSession().setAttribute("user", updated);
            req.setAttribute("profileSuccess", "Cập nhật thông tin tài khoản thành công.");
            return updated;
        } catch (IllegalArgumentException e) {
            req.setAttribute("profileError", e.getMessage());
            return currentUser;
        }
    }

    private void handleChangePassword(HttpServletRequest req, User currentUser) {
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.changePassword(currentUser.getId(), currentPassword, newPassword, confirmPassword);
            req.setAttribute("passwordSuccess", "Đổi mật khẩu thành công.");
        } catch (IllegalArgumentException e) {
            req.setAttribute("passwordError", e.getMessage());
        }
    }

    private User getLoggedInFreshUser(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User sessionUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }

        User freshUser = userDAO.findById(sessionUser.getId());
        if (freshUser == null || !freshUser.isActive()) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }

        session.setAttribute("user", freshUser);
        return freshUser;
    }

    private void loadProfileData(HttpServletRequest req, User user) {
        req.setAttribute("profileUser", user);
        req.setAttribute("isAdmin", user instanceof Admin);
        if (user instanceof Customer) {
            req.setAttribute("orders", orderDAO.findByCustomerId(user.getId()));
        }
    }

    private void setNoCacheHeaders(HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
    }
}
