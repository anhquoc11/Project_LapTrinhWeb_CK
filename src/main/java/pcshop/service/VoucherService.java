package pcshop.service;

import pcshop.business.order.Cart;
import pcshop.business.order.LineItem;
import pcshop.business.product.Product;
import pcshop.business.voucher.ProductVoucher;
import pcshop.business.voucher.ShippingVoucher;
import pcshop.business.voucher.Voucher;
import pcshop.dao.VoucherDAO;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class VoucherService {

    private final VoucherDAO voucherDAO = new VoucherDAO();

    public Voucher validateVoucher(String code, double orderSubtotal) throws IllegalArgumentException {
        return validateVoucher(code, orderSubtotal, null, null);
    }

    public Voucher validateVoucher(String code, double orderSubtotal, Cart cart, String shippingAddress)
            throws IllegalArgumentException {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã giảm giá.");
        }

        Voucher voucher = voucherDAO.findByCode(code);
        if (voucher == null) {
            throw new IllegalArgumentException("Mã giảm giá không tồn tại.");
        }

        if (!voucher.isActive()) {
            throw new IllegalArgumentException("Mã giảm giá đã bị vô hiệu hóa.");
        }

        if (voucher.getUsageLimit() > 0 && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng.");
        }

        LocalDate today = LocalDate.now();
        LocalDate start = toLocalDate(voucher.getStartDate());
        LocalDate end = toLocalDate(voucher.getEndDate());

        if (start != null && today.isBefore(start)) {
            throw new IllegalArgumentException("Mã giảm giá chưa đến thời gian áp dụng.");
        }
        if (end != null && today.isAfter(end)) {
            throw new IllegalArgumentException("Mã giảm giá đã hết hạn.");
        }

        if (voucher instanceof ProductVoucher pv) {
            if (orderSubtotal < pv.getMinOrderValue()) {
                throw new IllegalArgumentException(
                        String.format("Đơn hàng cần tối thiểu %,.0f đ để áp dụng mã này.", pv.getMinOrderValue())
                );
            }
            if (!pv.isForAll() && cart != null && cart.getItems() != null) {
                boolean hasEligibleProduct = false;
                for (LineItem item : cart.getItems()) {
                    if (item.getProduct() == null) continue;
                    for (Product p : pv.getProducts()) {
                        if (p.getId() == item.getProduct().getId()) {
                            hasEligibleProduct = true;
                            break;
                        }
                    }
                    if (hasEligibleProduct) break;
                }
                if (!hasEligibleProduct) {
                    throw new IllegalArgumentException("Mã giảm giá không áp dụng cho sản phẩm trong giỏ hàng.");
                }
            }
        } else if (voucher instanceof ShippingVoucher sv) {
            if (shippingAddress != null && !shippingAddress.isBlank()
                    && sv.getApplicableProvinces() != null && !sv.getApplicableProvinces().isEmpty()) {
                String addrLower = shippingAddress.toLowerCase();
                boolean matched = false;
                for (String prov : sv.getApplicableProvinces()) {
                    if (prov != null && !prov.isBlank() && addrLower.contains(prov.trim().toLowerCase())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    throw new IllegalArgumentException("Mã vận chuyển không áp dụng cho khu vực giao hàng của bạn.");
                }
            }
        }

        return voucher;
    }

    public double calculateDiscount(Voucher voucher, double orderSubtotal, double shippingFee) {
        if (voucher == null) {
            return 0.0;
        }

        double discount = 0.0;

        if (voucher instanceof ProductVoucher) {
            if ("PERCENT".equalsIgnoreCase(voucher.getDiscountType())) {
                discount = orderSubtotal * (voucher.getDiscount() / 100.0);
                if (voucher.getMaxDiscount() > 0 && discount > voucher.getMaxDiscount()) {
                    discount = voucher.getMaxDiscount();
                }
            } else {
                discount = voucher.getDiscount();
            }
            discount = Math.min(discount, orderSubtotal);
        } else if (voucher instanceof ShippingVoucher) {
            if ("PERCENT".equalsIgnoreCase(voucher.getDiscountType())) {
                discount = shippingFee * (voucher.getDiscount() / 100.0);
                if (voucher.getMaxDiscount() > 0 && discount > voucher.getMaxDiscount()) {
                    discount = voucher.getMaxDiscount();
                }
            } else {
                discount = voucher.getDiscount();
            }
            discount = Math.min(discount, shippingFee);
        }

        return Math.max(0.0, discount);
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) return null;
        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
