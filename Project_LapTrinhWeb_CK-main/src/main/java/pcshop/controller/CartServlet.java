package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.order.Cart;
import pcshop.business.voucher.Voucher;
import pcshop.service.CartService;
import pcshop.service.VoucherService;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final double DEFAULT_SHIPPING_FEE = 30000.0;
    private final CartService cartService = new CartService();
    private final VoucherService voucherService = new VoucherService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Cart cart = cartService.getOrCreateCart((Cart) session.getAttribute("cart"));
        session.setAttribute("cart", cart);
        session.setAttribute("cartCount", cartService.getTotalItemCount(cart));

        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Cart cart = cartService.getOrCreateCart((Cart) session.getAttribute("cart"));
        String action = request.getParameter("action");

        if (action == null) {
            action = "view";
        }

        switch (action) {
            case "add": {
                int variantId = parseInt(request.getParameter("variantId"), 0);
                int productId = parseInt(request.getParameter("productId"), 0);
                int quantity = parseInt(request.getParameter("quantity"), 1);
                boolean added = variantId > 0
                        ? cartService.addVariantToCart(cart, variantId, quantity)
                        : cartService.addToCart(cart, productId, quantity);
                if (added) {
                    request.setAttribute("message", "Đã thêm sản phẩm vào giỏ hàng.");
                } else {
                    request.setAttribute("error", "Không thể thêm sản phẩm vào giỏ hàng (sản phẩm hết hàng hoặc không tồn tại).");
                }
                break;
            }
            case "update": {
                int id = parseInt(request.getParameter("variantId"), parseInt(request.getParameter("productId"), 0));
                int quantity = parseInt(request.getParameter("quantity"), 1);
                cartService.updateQuantity(cart, id, quantity);
                request.setAttribute("message", "Đã cập nhật số lượng.");
                break;
            }
            case "remove": {
                int id = parseInt(request.getParameter("variantId"), parseInt(request.getParameter("productId"), 0));
                cartService.removeFromCart(cart, id);
                request.setAttribute("message", "Đã xóa sản phẩm khỏi giỏ hàng.");
                break;
            }
            case "applyVoucher": {
                String code = request.getParameter("voucherCode");
                try {
                    Voucher voucher = voucherService.validateVoucher(code, cart.getTotalAmount(), cart, null);
                    double discount = voucherService.calculateDiscount(voucher, cart.getTotalAmount(), DEFAULT_SHIPPING_FEE);
                    session.setAttribute("appliedVoucher", voucher);
                    session.setAttribute("discountAmount", discount);
                    request.setAttribute("message", "Áp dụng mã giảm giá " + voucher.getCode() + " thành công!");
                } catch (IllegalArgumentException e) {
                    session.removeAttribute("appliedVoucher");
                    session.removeAttribute("discountAmount");
                    request.setAttribute("error", e.getMessage());
                }
                break;
            }
            default:
                break;
        }

        session.setAttribute("cart", cart);
        session.setAttribute("cartCount", cartService.getTotalItemCount(cart));

        Voucher currentVoucher = (Voucher) session.getAttribute("appliedVoucher");
        if (currentVoucher != null) {
            try {
                double discount = voucherService.calculateDiscount(currentVoucher, cart.getTotalAmount(), DEFAULT_SHIPPING_FEE);
                session.setAttribute("discountAmount", discount);
            } catch (Exception ignored) {
                session.removeAttribute("appliedVoucher");
                session.removeAttribute("discountAmount");
            }
        }

        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    private int parseInt(String value, int defaultVal) {
        if (value == null || value.isBlank()) return defaultVal;
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
