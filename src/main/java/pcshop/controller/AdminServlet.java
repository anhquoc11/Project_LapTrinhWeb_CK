package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import pcshop.business.enums.OrderStatus;
import pcshop.business.enums.RankCustomer;
import pcshop.business.order.Order;
import pcshop.business.product.*;
import pcshop.business.user.User;
import pcshop.business.voucher.ProductVoucher;
import pcshop.business.voucher.ShippingVoucher;
import pcshop.business.voucher.Voucher;
import pcshop.dao.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@WebServlet(urlPatterns = {
        "/admin",
        "/admin/dashboard",
        "/admin/categories",
        "/admin/products",
        "/admin/orders",
        "/admin/users",
        "/admin/vouchers"
})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 25
)
public class AdminServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        moveFlashError(req);
        String path = req.getServletPath();
        switch (path) {
            case "/admin/categories" -> showCategories(req, resp);
            case "/admin/products" -> showProducts(req, resp);
            case "/admin/orders" -> showOrders(req, resp);
            case "/admin/users" -> showUsers(req, resp);
            case "/admin/vouchers" -> showVouchers(req, resp);
            default -> showDashboard(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        switch (action) {
            case "saveCategory" -> handleSaveCategory(req, resp);
            case "deleteCategory" -> handleDeleteCategory(req, resp);
            case "addProduct" -> handleAddProduct(req, resp);
            case "updateProduct" -> handleUpdateProduct(req, resp);
            case "addVariant" -> handleAddVariant(req, resp);
            case "updateVariant" -> handleUpdateVariant(req, resp);
            case "deleteVariant" -> handleDeleteVariant(req, resp);
            case "deleteProduct" -> handleDeleteProduct(req, resp);
            case "updateOrderStatus" -> handleUpdateOrderStatus(req, resp);
            case "toggleUserActive" -> handleToggleUserActive(req, resp);
            case "addVoucher" -> handleAddVoucher(req, resp);
            case "updateVoucher" -> handleUpdateVoucher(req, resp);
            case "toggleVoucherActive" -> handleToggleVoucherActive(req, resp);
            case "deleteVoucher" -> handleDeleteVoucher(req, resp);
            default -> resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        }
    }

    private void showDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("totalProducts", productDAO.countAll());
        req.setAttribute("totalCategories", categoryDAO.countAll());
        req.setAttribute("totalOrders", orderDAO.countAll());
        req.setAttribute("pendingOrders", orderDAO.countByStatus(OrderStatus.PENDING));
        req.setAttribute("totalUsers", userDAO.countAll());
        req.setAttribute("totalVouchers", voucherDAO.countAll());
        req.setAttribute("totalRevenue", orderDAO.getTotalRevenue());
        req.setAttribute("lowStockVariants", productDAO.findLowStockVariants(5));

        List<Order> allOrders = orderDAO.findAll();
        req.setAttribute("recentOrders", allOrders.size() > 5 ? allOrders.subList(0, 5) : allOrders);
        req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
    }

    private void showCategories(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("categories", categoryDAO.findAll());
        int editId = parseInt(req.getParameter("editId"), 0);
        if (editId > 0) {
            req.setAttribute("editCategory", categoryDAO.findById(editId));
        }
        req.getRequestDispatcher("/admin/categories.jsp").forward(req, resp);
    }

    private void showProducts(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("products", productDAO.findAll());
        req.setAttribute("categories", categoryDAO.findAll());
        int editProductId = parseInt(req.getParameter("editProductId"), 0);
        if (editProductId > 0) {
            req.setAttribute("editProduct", productDAO.findByIdWithDetails(editProductId));
        }
        int editVariantId = parseInt(req.getParameter("editVariantId"), 0);
        if (editVariantId > 0) {
            req.setAttribute("editVariant", productDAO.findVariantById(editVariantId));
        }
        req.getRequestDispatcher("/admin/products.jsp").forward(req, resp);
    }

    private void showOrders(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("orders", orderDAO.findAll());
        req.setAttribute("statuses", OrderStatus.values());
        req.getRequestDispatcher("/admin/orders.jsp").forward(req, resp);
    }

    private void showUsers(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("users", userDAO.findAll());
        req.getRequestDispatcher("/admin/users.jsp").forward(req, resp);
    }

    private void showVouchers(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("vouchers", voucherDAO.findAll());
        req.setAttribute("ranks", RankCustomer.values());
        req.setAttribute("products", productDAO.findAll());
        int editVoucherId = parseInt(req.getParameter("editVoucherId"), 0);
        if (editVoucherId > 0) {
            req.setAttribute("editVoucher", voucherDAO.findById(editVoucherId));
        }
        req.getRequestDispatcher("/admin/vouchers.jsp").forward(req, resp);
    }

    private void handleSaveCategory(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        String name = req.getParameter("name");
        String description = req.getParameter("description");

        if (name != null && !name.isBlank()) {
            if (id > 0) {
                Category category = categoryDAO.findById(id);
                if (category != null) {
                    category.setName(name.trim());
                    category.setDescription(description);
                    categoryDAO.update(category);
                }
            } else {
                categoryDAO.save(new Category(name.trim(), description));
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }

    private void handleDeleteCategory(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        if (id > 0) {
            if (categoryDAO.countProductsInCategory(id) > 0) {
                setFlashError(req, "Không thể xóa danh mục đang chứa sản phẩm. Hãy chuyển hoặc xóa sản phẩm trước.");
            } else {
                categoryDAO.delete(id);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }

    private void handleAddProduct(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String productType = req.getParameter("productType");
        Product product;

        if ("Peripheral".equals(productType)) {
            Peripheral peripheral = new Peripheral();
            peripheral.setConnectionType(req.getParameter("connectionType"));
            peripheral.setSupportedOS(req.getParameter("supportedOS"));
            product = peripheral;
        } else {
            PCComponent comp = new PCComponent();
            comp.setSocket(req.getParameter("socket"));
            comp.setPowerConsumptionW(parseInt(req.getParameter("powerConsumptionW"), 0));
            comp.setComponentType(req.getParameter("componentType"));
            comp.setRamType(req.getParameter("ramType"));
            comp.setFormFactor(req.getParameter("formFactor"));
            product = comp;
        }

        product.setName(req.getParameter("name"));
        product.setBrand(req.getParameter("brand"));
        product.setSpecifications(req.getParameter("specifications"));
        product.setDescription(req.getParameter("description"));

        int categoryId = parseInt(req.getParameter("categoryId"), 0);
        if (categoryId > 0) {
            product.setCategory(categoryDAO.findById(categoryId));
        }

        String sku = req.getParameter("sku");
        if (sku == null || sku.isBlank() || productDAO.existsBySku(sku, null)) {
            setFlashError(req, "SKU không hợp lệ hoặc đã tồn tại: " + sku);
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        ProductVariant variant = new ProductVariant();
        variant.setSku(sku.trim());
        variant.setPrice(Math.max(0, parseDouble(req.getParameter("price"), 0)));
        variant.setStockQuantity(Math.max(0, parseInt(req.getParameter("stockQuantity"), 0)));
        variant.setWarrantyMonths(Math.max(0, parseInt(req.getParameter("warrantyMonths"), 12)));
        variant.setAttributes(req.getParameter("attributes"));
        variant.setActive(true);

        saveUploadedImages(req, variant);
        product.addVariant(variant);
        productDAO.save(product);

        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void handleUpdateProduct(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int productId = parseInt(req.getParameter("productId"), 0);
        Product product = productDAO.findByIdWithDetails(productId);
        if (product != null) {
            product.setName(req.getParameter("name"));
            product.setBrand(req.getParameter("brand"));
            product.setSpecifications(req.getParameter("specifications"));
            product.setDescription(req.getParameter("description"));

            int categoryId = parseInt(req.getParameter("categoryId"), 0);
            if (categoryId > 0) {
                product.setCategory(categoryDAO.findById(categoryId));
            }

            if (product instanceof PCComponent comp) {
                comp.setSocket(req.getParameter("socket"));
                comp.setPowerConsumptionW(Math.max(0, parseInt(req.getParameter("powerConsumptionW"), 0)));
                comp.setComponentType(req.getParameter("componentType"));
                comp.setRamType(req.getParameter("ramType"));
                comp.setFormFactor(req.getParameter("formFactor"));
            } else if (product instanceof Peripheral peripheral) {
                peripheral.setConnectionType(req.getParameter("connectionType"));
                peripheral.setSupportedOS(req.getParameter("supportedOS"));
            }

            productDAO.update(product);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void handleAddVariant(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int productId = parseInt(req.getParameter("productId"), 0);
        String sku = req.getParameter("sku");
        if (sku == null || sku.isBlank() || productDAO.existsBySku(sku, null)) {
            setFlashError(req, "SKU không hợp lệ hoặc đã tồn tại: " + sku);
            resp.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }

        Product product = productDAO.findByIdWithDetails(productId);
        if (product != null) {
            ProductVariant variant = new ProductVariant();
            variant.setSku(sku.trim());
            variant.setPrice(Math.max(0, parseDouble(req.getParameter("price"), 0)));
            variant.setStockQuantity(Math.max(0, parseInt(req.getParameter("stockQuantity"), 0)));
            variant.setWarrantyMonths(Math.max(0, parseInt(req.getParameter("warrantyMonths"), 12)));
            variant.setAttributes(req.getParameter("attributes"));
            variant.setActive(true);

            saveUploadedImages(req, variant);
            product.addVariant(variant);
            productDAO.update(product);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void handleUpdateVariant(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int variantId = parseInt(req.getParameter("variantId"), 0);
        String sku = req.getParameter("sku");
        if (sku == null || sku.isBlank() || productDAO.existsBySku(sku, variantId)) {
            setFlashError(req, "SKU không hợp lệ hoặc bị trùng với biến thể khác: " + sku);
            resp.sendRedirect(req.getContextPath() + "/admin/products?editVariantId=" + variantId);
            return;
        }

        ProductVariant variant = productDAO.findVariantById(variantId);
        if (variant != null) {
            variant.setSku(sku.trim());
            variant.setPrice(Math.max(0, parseDouble(req.getParameter("price"), variant.getPrice())));
            variant.setStockQuantity(Math.max(0, parseInt(req.getParameter("stockQuantity"), variant.getStockQuantity())));
            variant.setWarrantyMonths(Math.max(0, parseInt(req.getParameter("warrantyMonths"), variant.getWarrantyMonths())));
            variant.setAttributes(req.getParameter("attributes"));
            variant.setActive("on".equals(req.getParameter("active")) || "true".equals(req.getParameter("active")));

            saveUploadedImages(req, variant);
            productDAO.updateVariant(variant);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void handleDeleteVariant(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int variantId = parseInt(req.getParameter("variantId"), 0);
        if (variantId > 0) {
            productDAO.deleteVariant(variantId);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void saveUploadedImages(HttpServletRequest req, ProductVariant variant)
            throws ServletException, IOException {
        String pictureDirPath = getServletContext().getRealPath("/picture");
        if (pictureDirPath == null) {
            return;
        }
        File pictureDir = new File(pictureDirPath);
        if (!pictureDir.exists()) {
            pictureDir.mkdirs();
        }

        int order = variant.getProductImages().size() + 1;
        for (Part part : req.getParts()) {
            if (!"imageFiles".equals(part.getName()) || part.getSize() <= 0) {
                continue;
            }
            String submitted = part.getSubmittedFileName();
            if (submitted == null || submitted.isBlank()) {
                continue;
            }
            String cleanName = Paths.get(submitted).getFileName().toString()
                    .replaceAll("[^a-zA-Z0-9._-]", "_");
            String savedName = System.currentTimeMillis() + "_" + order + "_" + cleanName;

            File destFile = new File(pictureDir, savedName);
            part.write(destFile.getAbsolutePath());

            ProductImage img = new ProductImage(savedName, order == 1, order);
            variant.addImage(img);
            order++;
        }
    }

    private void handleDeleteProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parseInt(req.getParameter("id"), 0);
        if (id > 0) {
            productDAO.softDelete(id);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private void handleUpdateOrderStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int orderId = parseInt(req.getParameter("orderId"), 0);
        String statusStr = req.getParameter("status");
        if (orderId > 0 && statusStr != null) {
            try {
                orderDAO.updateStatus(orderId, OrderStatus.valueOf(statusStr));
            } catch (IllegalStateException e) {
                setFlashError(req, e.getMessage());
            } catch (IllegalArgumentException ignored) {
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/orders");
    }

    private void handleToggleUserActive(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = parseInt(req.getParameter("userId"), 0);
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser != null && currentUser.getId() == userId) {
            setFlashError(req, "Không thể tự khóa tài khoản Admin đang đăng nhập!");
            resp.sendRedirect(req.getContextPath() + "/admin/users");
            return;
        }
        if (userId > 0) {
            userDAO.toggleActive(userId);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }

    private void handleAddVoucher(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String voucherType = req.getParameter("voucherType");
        Voucher voucher;

        if ("ShippingVoucher".equals(voucherType)) {
            ShippingVoucher sv = new ShippingVoucher();
            String provincesRaw = req.getParameter("applicableProvinces");
            if (provincesRaw != null && !provincesRaw.isBlank()) {
                List<String> provinces = new ArrayList<>();
                for (String p : provincesRaw.split(",")) {
                    if (!p.isBlank()) {
                        provinces.add(p.trim());
                    }
                }
                sv.setApplicableProvinces(provinces);
            }
            voucher = sv;
        } else {
            ProductVoucher pv = new ProductVoucher();
            pv.setMinOrderValue(parseDouble(req.getParameter("minOrderValue"), 0));
            boolean forAll = "on".equals(req.getParameter("forAll")) || "true".equals(req.getParameter("forAll"));
            pv.setForAll(forAll);
            if (!forAll) {
                String[] productIds = req.getParameterValues("productIds");
                if (productIds != null) {
                    List<Product> selectedProducts = new ArrayList<>();
                    for (String pidStr : productIds) {
                        int pid = parseInt(pidStr, 0);
                        if (pid > 0) {
                            Product prod = productDAO.findById(pid);
                            if (prod != null) selectedProducts.add(prod);
                        }
                    }
                    pv.setProducts(selectedProducts);
                }
            }
            voucher = pv;
        }

        String code = req.getParameter("code");
        if (code == null || code.isBlank() || voucherDAO.existsByCode(code, null)) {
            setFlashError(req, "Mã voucher không hợp lệ hoặc đã tồn tại: " + code);
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
            return;
        }

        Date startDate = parseDate(req.getParameter("startDate"));
        Date endDate = parseDate(req.getParameter("endDate"));
        if (startDate == null || endDate == null || !endDate.after(startDate)) {
            setFlashError(req, "Ngày kết thúc phải lớn hơn ngày bắt đầu!");
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
            return;
        }

        String discountType = "FIXED".equals(req.getParameter("discountType")) ? "FIXED" : "PERCENT";
        double discount = parseDouble(req.getParameter("discount"), 0);
        if (discount <= 0 || ("PERCENT".equals(discountType) && discount > 100)) {
            setFlashError(req, "Mức giảm phải > 0" + ("PERCENT".equals(discountType) ? " và <= 100%" : "") + "!");
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
            return;
        }

        voucher.setCode(code.trim().toUpperCase());
        voucher.setDiscountType(discountType);
        voucher.setDiscount(discount);
        voucher.setMaxDiscount(Math.max(0, parseDouble(req.getParameter("maxDiscount"), 0)));
        voucher.setUsageLimit(Math.max(1, parseInt(req.getParameter("usageLimit"), 100)));
        voucher.setUsedCount(0);
        voucher.setStartDate(startDate);
        voucher.setEndDate(endDate);
        voucher.setActive(true);

        String[] rankValues = req.getParameterValues("ranks");
        if (rankValues != null) {
            List<RankCustomer> ranks = new ArrayList<>();
            for (String r : rankValues) {
                try {
                    ranks.add(RankCustomer.valueOf(r));
                } catch (IllegalArgumentException ignored) {
                }
            }
            voucher.setRank(ranks);
        }

        voucherDAO.save(voucher);
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void handleUpdateVoucher(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int voucherId = parseInt(req.getParameter("voucherId"), 0);
        Voucher voucher = voucherDAO.findById(voucherId);
        if (voucher == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
            return;
        }

        String code = req.getParameter("code");
        if (code == null || code.isBlank() || voucherDAO.existsByCode(code, voucherId)) {
            setFlashError(req, "Mã voucher không hợp lệ hoặc bị trùng: " + code);
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers?editVoucherId=" + voucherId);
            return;
        }

        Date startDate = parseDate(req.getParameter("startDate"));
        Date endDate = parseDate(req.getParameter("endDate"));
        if (startDate == null || endDate == null || !endDate.after(startDate)) {
            setFlashError(req, "Ngày kết thúc phải lớn hơn ngày bắt đầu!");
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers?editVoucherId=" + voucherId);
            return;
        }

        String discountType = "FIXED".equals(req.getParameter("discountType")) ? "FIXED" : "PERCENT";
        double discount = parseDouble(req.getParameter("discount"), 0);
        if (discount <= 0 || ("PERCENT".equals(discountType) && discount > 100)) {
            setFlashError(req, "Mức giảm phải > 0" + ("PERCENT".equals(discountType) ? " và <= 100%" : "") + "!");
            resp.sendRedirect(req.getContextPath() + "/admin/vouchers?editVoucherId=" + voucherId);
            return;
        }

        voucher.setCode(code.trim().toUpperCase());
        voucher.setDiscountType(discountType);
        voucher.setDiscount(discount);
        voucher.setMaxDiscount(Math.max(0, parseDouble(req.getParameter("maxDiscount"), 0)));
        voucher.setUsageLimit(Math.max(1, parseInt(req.getParameter("usageLimit"), 100)));
        voucher.setStartDate(startDate);
        voucher.setEndDate(endDate);

        String[] rankValues = req.getParameterValues("ranks");
        List<RankCustomer> ranks = new ArrayList<>();
        if (rankValues != null) {
            for (String r : rankValues) {
                try {
                    ranks.add(RankCustomer.valueOf(r));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        voucher.setRank(ranks);

        if (voucher instanceof ProductVoucher pv) {
            pv.setMinOrderValue(parseDouble(req.getParameter("minOrderValue"), 0));
            boolean forAll = "on".equals(req.getParameter("forAll")) || "true".equals(req.getParameter("forAll"));
            pv.setForAll(forAll);
            if (forAll) {
                pv.getProducts().clear();
            } else {
                String[] productIds = req.getParameterValues("productIds");
                List<Product> selectedProducts = new ArrayList<>();
                if (productIds != null) {
                    for (String pidStr : productIds) {
                        int pid = parseInt(pidStr, 0);
                        if (pid > 0) {
                            Product prod = productDAO.findById(pid);
                            if (prod != null) selectedProducts.add(prod);
                        }
                    }
                }
                pv.setProducts(selectedProducts);
            }
        } else if (voucher instanceof ShippingVoucher sv) {
            String provincesRaw = req.getParameter("applicableProvinces");
            List<String> provinces = new ArrayList<>();
            if (provincesRaw != null && !provincesRaw.isBlank()) {
                for (String p : provincesRaw.split(",")) {
                    if (!p.isBlank()) provinces.add(p.trim());
                }
            }
            sv.setApplicableProvinces(provinces);
        }

        voucherDAO.update(voucher);
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void handleToggleVoucherActive(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int voucherId = parseInt(req.getParameter("voucherId"), 0);
        if (voucherId > 0) {
            voucherDAO.toggleActive(voucherId);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void handleDeleteVoucher(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int voucherId = parseInt(req.getParameter("voucherId"), 0);
        if (voucherId > 0) {
            voucherDAO.delete(voucherId);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private void setFlashError(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute("flashError", msg);
    }

    private void moveFlashError(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object err = session.getAttribute("flashError");
            if (err != null) {
                req.setAttribute("errorMsg", err.toString());
                session.removeAttribute("flashError");
            }
        }
    }

    private int parseInt(String value, int defaultVal) {
        if (value == null || value.isBlank()) return defaultVal;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private double parseDouble(String value, double defaultVal) {
        if (value == null || value.isBlank()) return defaultVal;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private Date parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(value.trim());
        } catch (ParseException e) {
            return null;
        }
    }
}
