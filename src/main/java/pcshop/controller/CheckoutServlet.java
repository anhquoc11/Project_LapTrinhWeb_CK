package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.order.Cart;
import pcshop.business.order.Order;
import pcshop.business.user.Customer;
import pcshop.business.voucher.Voucher;
import pcshop.service.OrderService;

import java.io.IOException;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final double DEFAULT_SHIPPING_FEE = 30000.0;
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        request.setAttribute("shippingFee", DEFAULT_SHIPPING_FEE);
        request.getRequestDispatcher("/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        String receiverName = request.getParameter("receiverName");
        String phone = request.getParameter("phone");
        String shippingAddress = request.getParameter("shippingAddress");
        String note = request.getParameter("note");
        String paymentMethod = request.getParameter("paymentMethod");

        if (receiverName == null || receiverName.isBlank()
                || phone == null || phone.isBlank()
                || shippingAddress == null || shippingAddress.isBlank()) {
            request.setAttribute("error", "Vui lòng điền đầy đủ thông tin người nhận, số điện thoại và địa chỉ.");
            request.setAttribute("shippingFee", DEFAULT_SHIPPING_FEE);
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
            return;
        }

        Customer customer = (session.getAttribute("user") instanceof Customer c) ? c : null;
        Voucher appliedVoucher = (Voucher) session.getAttribute("appliedVoucher");

        try {
            Order order = orderService.placeOrder(
                    customer,
                    cart,
                    receiverName.trim(),
                    phone.trim(),
                    shippingAddress.trim(),
                    note != null ? note.trim() : "",
                    paymentMethod,
                    appliedVoucher,
                    DEFAULT_SHIPPING_FEE
            );

            session.removeAttribute("cart");
            session.removeAttribute("appliedVoucher");
            session.removeAttribute("discountAmount");
            session.setAttribute("cartCount", 0);

            request.setAttribute("order", order);
            request.getRequestDispatcher("/thanks.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("shippingFee", DEFAULT_SHIPPING_FEE);
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
        }
    }
}
