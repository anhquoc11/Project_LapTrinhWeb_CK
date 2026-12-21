package pcshop.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import pcshop.business.enums.OrderStatus;
import pcshop.business.order.Cart;
import pcshop.business.order.LineItem;
import pcshop.business.order.Order;
import pcshop.business.order.Payment;
import pcshop.business.product.ProductVariant;
import pcshop.business.user.Customer;
import pcshop.business.voucher.Voucher;
import pcshop.dao.DBUtil;
import pcshop.dao.OrderDAO;
import pcshop.dao.VoucherDAO;
import pcshop.util.MailUtil;

import java.util.Date;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final VoucherService voucherService = new VoucherService();

    public Order placeOrder(Customer customer,
                            Cart cart,
                            String receiverName,
                            String phone,
                            String shippingAddress,
                            String note,
                            String paymentMethod,
                            Voucher appliedVoucher,
                            double shippingFee) {

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống, không thể đặt hàng.");
        }

        EntityManager em = DBUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            double subtotal = cart.getTotalAmount();
            double discountAmount = 0.0;
            Voucher managedVoucher = null;

            if (appliedVoucher != null && appliedVoucher.getId() > 0) {
                managedVoucher = em.find(Voucher.class, appliedVoucher.getId());
                if (managedVoucher != null) {
                    discountAmount = voucherService.calculateDiscount(managedVoucher, subtotal, shippingFee);
                    managedVoucher.setUsedCount(managedVoucher.getUsedCount() + 1);
                    voucherDAO.update(managedVoucher, em);
                }
            }

            double finalTotal = Math.max(0.0, subtotal - discountAmount + shippingFee);

            Order order = new Order();
            order.setCreatedAt(new Date());
            order.setStatus(OrderStatus.PENDING);
            order.setReceiverName(receiverName);
            order.setPhone(phone);
            order.setShippingAddress(shippingAddress);
            order.setNote(note);
            order.setShippingFee(shippingFee);
            order.setDiscountAmount(discountAmount);
            order.setTotalAmount(finalTotal);
            order.setVoucher(managedVoucher);

            if (customer != null && customer.getId() > 0) {
                order.setCustomerId(customer.getId());
                Customer managedCustomer = em.find(Customer.class, customer.getId());
                if (managedCustomer != null) {
                    managedCustomer.setTotalSpent(managedCustomer.getTotalSpent() + finalTotal);
                    em.merge(managedCustomer);
                }
            } else {
                order.setCustomerId(0);
            }

            for (LineItem cartItem : cart.getItems()) {
                int variantId = cartItem.getProductVariantId();
                if (variantId > 0) {
                    ProductVariant variant = em.find(ProductVariant.class, variantId);
                    if (variant == null || variant.getStockQuantity() < cartItem.getQuantity()) {
                        throw new IllegalStateException("Sản phẩm không đủ tồn kho.");
                    }
                    variant.setStockQuantity(variant.getStockQuantity() - cartItem.getQuantity());
                    em.merge(variant);
                }
                LineItem orderItem = new LineItem();
                orderItem.setProductVariantId(variantId);
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setOrder(order);
                order.getOrderItems().add(orderItem);
            }

            Payment payment = new Payment();
            payment.setProvider(paymentMethod != null ? paymentMethod : "COD");
            payment.setAmount(finalTotal);
            payment.setStatus("UNPAID");
            payment.setPaidAt(new Date());
            order.setPayment(payment);

            orderDAO.insert(order, em);

            trans.commit();

            String email = (customer != null && customer.getEmail() != null) ? customer.getEmail() : "";
            MailUtil.sendOrderConfirmation(email, receiverName, order.getId(), finalTotal);

            return order;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Đặt hàng thất bại: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
