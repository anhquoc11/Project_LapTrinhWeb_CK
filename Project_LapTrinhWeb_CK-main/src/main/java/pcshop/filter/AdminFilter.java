package pcshop.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.user.Admin;
import pcshop.business.user.User;

import java.io.IOException;

@WebFilter("/admin/*")
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Không lưu cache để tránh bấm Back sau khi logout vẫn thấy trang admin
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // Chưa đăng nhập -> chuyển về trang đăng nhập
        if (currentUser == null) {
            String contextPath = req.getContextPath();
            res.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        // Đã đăng nhập nhưng không phải Admin -> trả về 403 Forbidden (hoặc chuyển về trang chủ)
        if (!(currentUser instanceof Admin)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập khu vực quản trị.");
            return;
        }

        chain.doFilter(request, response);
    }
}