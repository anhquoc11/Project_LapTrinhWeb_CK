package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.product.Product;
import pcshop.business.product.Review;
import pcshop.business.user.User;
import pcshop.dao.ProductDAO;
import pcshop.dao.ReviewDAO;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("id"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        Product product = productDAO.findByIdWithDetails(productId);
        if (product == null || !product.isActive()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm");
            return;
        }

        List<Review> reviews = reviewDAO.findByProductId(productId);
        double avgRating = reviewDAO.getAverageRating(productId);
        long reviewCount = reviewDAO.countByProductId(productId);

        req.setAttribute("product", product);
        req.setAttribute("reviews", reviews);
        req.setAttribute("avgRating", avgRating);
        req.setAttribute("reviewCount", reviewCount);

        req.getRequestDispatcher("/product_detail.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(req.getParameter("productId"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        String action = req.getParameter("action");
        if ("deleteReview".equals(action)) {
            int reviewId = parseIntOrZero(req.getParameter("reviewId"));
            Review existing = reviewDAO.findById(reviewId);
            if (existing != null && existing.getCustomerId() == user.getId()) {
                reviewDAO.delete(reviewId);
            }
            resp.sendRedirect(req.getContextPath() + "/product?id=" + productId);
            return;
        }

        int rating = parseRating(req.getParameter("rating"));
        String comment = req.getParameter("comment");

        if ("updateReview".equals(action)) {
            int reviewId = parseIntOrZero(req.getParameter("reviewId"));
            Review existing = reviewDAO.findById(reviewId);
            if (existing != null && existing.getCustomerId() == user.getId()
                    && comment != null && !comment.isBlank()) {
                existing.updateRating(rating);
                existing.updateComment(comment.trim());
                reviewDAO.update(existing);
            }
            resp.sendRedirect(req.getContextPath() + "/product?id=" + productId);
            return;
        }

        Product product = productDAO.findById(productId);
        if (product != null && product.isActive() && comment != null && !comment.isBlank()) {
            Review review = new Review();
            review.setCustomerId(user.getId());
            review.setProduct(product);
            review.setRating(rating);
            review.setComment(comment.trim());
            review.setCreatedAt(new Date());
            reviewDAO.save(review);
        }

        resp.sendRedirect(req.getContextPath() + "/product?id=" + productId);
    }

    private int parseIntOrZero(String value) {
        if (value == null || value.isBlank()) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseRating(String value) {
        try {
            int r = Integer.parseInt(value);
            return Math.max(1, Math.min(5, r));
        } catch (Exception e) {
            return 5;
        }
    }
}
