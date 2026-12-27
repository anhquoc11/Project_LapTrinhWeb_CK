package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.order.Cart;
import pcshop.business.pcbuilder.CompatibilityResult;
import pcshop.business.pcbuilder.PCBuild;
import pcshop.business.pcbuilder.UserPCConfig;
import pcshop.business.product.PCComponent;
import pcshop.business.user.User;
import pcshop.dao.PCBuildDAO;
import pcshop.dao.PCConfigDAO;
import pcshop.dao.ProductDAO;
import pcshop.service.CartService;
import pcshop.service.PCBuilderService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/pc-builder")
public class PCBuilderServlet extends HttpServlet {

    private static final String SESSION_CONFIG_KEY = "myPcConfig";
    private static final String SESSION_CONFIG_USER_ID_KEY = "myPcConfigLoadedUserId";
    private static final int PAGE_SIZE = 20;

    private final ProductDAO productDAO = new ProductDAO();
    private final PCConfigDAO pcConfigDAO = new PCConfigDAO();
    private final PCBuildDAO pcBuildDAO = new PCBuildDAO();
    private final PCBuilderService pcBuilderService = new PCBuilderService();
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        long budget = parseLongOrDefault(req.getParameter("budget"), 15000000L);
        String useCase = req.getParameter("useCase");
        String cpuBrand = req.getParameter("cpuBrand");

        List<PCBuild> recommendedBuilds = pcBuildDAO.recommendBuilds(budget, useCase, cpuBrand, 3);
        req.setAttribute("recommendedBuilds", recommendedBuilds);
        req.setAttribute("budget", budget);
        req.setAttribute("selectedUseCase", useCase);
        req.setAttribute("selectedCpuBrand", cpuBrand);

        UserPCConfig userConfig = loadCurrentConfig(req);
        renderPage(req, resp, userConfig);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(true);
        User currentUser = (User) session.getAttribute("user");
        String action = req.getParameter("action");

        // 1. Tự động Build PC theo ngân sách & tác vụ
        if ("autoBuild".equals(action)) {
            long budget = parseLongOrDefault(req.getParameter("budget"), 15000000L);
            String useCase = req.getParameter("useCase");
            String cpuBrand = req.getParameter("cpuBrand");

            List<PCBuild> recommendedBuilds = pcBuildDAO.recommendBuilds(budget, useCase, cpuBrand, 3);
            req.setAttribute("recommendedBuilds", recommendedBuilds);
            req.setAttribute("budget", budget);
            req.setAttribute("selectedUseCase", useCase);
            req.setAttribute("selectedCpuBrand", cpuBrand);

            if (recommendedBuilds.isEmpty()) {
                req.setAttribute("error", "Không tìm thấy cấu hình nào trong mức ngân sách này. Hãy thử tăng ngân sách lên tối thiểu 10.000.000đ.");
            } else {
                req.setAttribute("success", "Hệ thống đã đề xuất " + recommendedBuilds.size() + " cấu hình tối ưu nhất cho bạn!");
            }

            renderPage(req, resp, loadCurrentConfig(req));
            return;
        }

        // 2. Thêm trọn bộ cấu hình vào Giỏ hàng (dùng cache tránh query 833 dòng lại)
        if ("addBuildToCart".equals(action)) {
            String buildId = req.getParameter("buildId");
            PCBuild build = pcBuildDAO.findById(buildId);
            if (build != null) {
                Cart cart = cartService.getOrCreateCart((Cart) session.getAttribute("cart"));
                List<PCComponent> allComponents = pcBuilderService.getComponentSnapshot(productDAO).components();

                addMatchingPartToCart(cart, allComponents, build.getCpuModel());
                addMatchingPartToCart(cart, allComponents, build.getGpuModel());
                addMatchingPartToCart(cart, allComponents, build.getMotherboardBrand() + " " + build.getMotherboardChipset() + " Series");
                addMatchingPartToCart(cart, allComponents, build.getRamBrand() + " " + build.getRamSizeGb() + "GB " + build.getRamType() + " " + build.getRamSpeedMhz() + "MHz");
                addMatchingPartToCart(cart, allComponents, build.getStorageType() + " " + build.getStorageCapacityGb() + "GB");
                addMatchingPartToCart(cart, allComponents, build.getPsuBrand() + " " + build.getPsuWattage() + "W");
                addMatchingPartToCart(cart, allComponents, build.getCoolerBrand() + " " + build.getCoolerType());
                addMatchingPartToCart(cart, allComponents, build.getCabinetBrand() + " " + build.getCabinetType());

                session.setAttribute("cart", cart);
                session.setAttribute("cartCount", cartService.getTotalItemCount(cart));
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }
        }

        // 3. Xóa cấu hình kiểm tra tương thích
        if ("clearConfig".equals(action)) {
            if (currentUser != null) {
                pcConfigDAO.deleteByUserId(currentUser.getId());
                session.setAttribute(SESSION_CONFIG_USER_ID_KEY, currentUser.getId());
            } else {
                session.removeAttribute(SESSION_CONFIG_USER_ID_KEY);
            }
            session.removeAttribute(SESSION_CONFIG_KEY);
            req.setAttribute("success", "Đã xóa thông số máy hiện tại.");
            renderPage(req, resp, null);
            return;
        }

        // 4. Lưu cấu hình kiểm tra tương thích thủ công (tái sử dụng config trong session, không query lặp)
        String configName = req.getParameter("configName");
        String socket = req.getParameter("socket");
        String ramType = req.getParameter("ramType");
        String formFactor = req.getParameter("formFactor");
        int psuWattage = parseIntOrZero(req.getParameter("psuWattage"));

        UserPCConfig userConfig = loadCurrentConfig(req);
        try {
            if (currentUser != null) {
                userConfig = pcBuilderService.saveConfigForUser(
                        currentUser.getId(), userConfig, configName, socket, ramType, formFactor, psuWattage);
                session.setAttribute(SESSION_CONFIG_KEY, userConfig);
                session.setAttribute(SESSION_CONFIG_USER_ID_KEY, currentUser.getId());
                req.setAttribute("success", "Đã lưu cấu hình máy của bạn và kiểm tra tương thích.");
            } else {
                userConfig = pcBuilderService.buildConfig(configName, socket, ramType, formFactor, psuWattage);
                session.setAttribute(SESSION_CONFIG_KEY, userConfig);
                req.setAttribute("success", "Đã áp dụng cấu hình tạm để kiểm tra.");
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        renderPage(req, resp, userConfig);
    }

    private void addMatchingPartToCart(Cart cart, List<PCComponent> components, String partName) {
        if (partName == null) return;
        for (PCComponent c : components) {
            if (c.getName() != null && c.getName().equalsIgnoreCase(partName.trim())) {
                if (c.getFirstActiveVariant() != null) {
                    cartService.addVariantToCart(cart, c.getFirstActiveVariant().getId(), 1);
                }
                break;
            }
        }
    }

    private UserPCConfig loadCurrentConfig(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;

        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            Integer loadedUserId = (Integer) session.getAttribute(SESSION_CONFIG_USER_ID_KEY);
            if (loadedUserId != null && loadedUserId == currentUser.getId()) {
                return (UserPCConfig) session.getAttribute(SESSION_CONFIG_KEY);
            }
            UserPCConfig dbConfig = pcConfigDAO.findByUserId(currentUser.getId());
            session.setAttribute(SESSION_CONFIG_USER_ID_KEY, currentUser.getId());
            if (dbConfig != null) {
                session.setAttribute(SESSION_CONFIG_KEY, dbConfig);
            } else {
                session.removeAttribute(SESSION_CONFIG_KEY);
            }
            return dbConfig;
        }
        return (UserPCConfig) session.getAttribute(SESSION_CONFIG_KEY);
    }

    private void renderPage(HttpServletRequest req, HttpServletResponse resp, UserPCConfig userConfig)
            throws ServletException, IOException {

        String typeFilter = req.getParameter("type");
        if (typeFilter != null) {
            typeFilter = typeFilter.trim();
            if (typeFilter.isEmpty()) typeFilter = null;
        }
        boolean onlyCompatible = "true".equals(req.getParameter("onlyCompatible"))
                || "on".equals(req.getParameter("onlyCompatible"));
        boolean hasConfig = userConfig != null && userConfig.hasAnySpec();

        // Lấy snapshot danh mục linh kiện + danh sách gợi ý từ cache (TTL 3 phút)
        PCBuilderService.ComponentCatalogSnapshot snapshot = pcBuilderService.getComponentSnapshot(productDAO);

        // Duyệt 1 lần duy nhất để đếm tương thích và lọc danh sách
        List<CompatibilityResult> allEvaluated =
                pcBuilderService.evaluateComponents(snapshot.components(), userConfig, typeFilter, false);

        int compatibleCount = 0;
        int incompatibleCount = 0;
        List<CompatibilityResult> filteredResults = onlyCompatible && hasConfig
                ? new ArrayList<>()
                : allEvaluated;

        for (CompatibilityResult r : allEvaluated) {
            if (r.isCompatible()) {
                compatibleCount++;
                if (onlyCompatible && hasConfig) {
                    filteredResults.add(r);
                }
            } else {
                incompatibleCount++;
            }
        }

        // Phân trang bảng linh kiện (20 dòng/trang thay vì render toàn bộ 833 dòng)
        int totalResults = filteredResults.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalResults / PAGE_SIZE));
        int currentPage = parseIntOrDefault(req.getParameter("page"), 1);
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalResults);
        List<CompatibilityResult> pageResults = totalResults > 0
                ? filteredResults.subList(fromIndex, toIndex)
                : List.of();

        if (req.getAttribute("recommendedBuilds") == null) {
            long defaultBudget = 15000000L;
            req.setAttribute("recommendedBuilds", pcBuildDAO.recommendBuilds(defaultBudget, null, null, 3));
            req.setAttribute("budget", defaultBudget);
        }

        req.setAttribute("useCaseOptions", pcBuildDAO.findDistinctUseCases());
        req.setAttribute("userConfig", userConfig);
        req.setAttribute("hasConfig", hasConfig);
        req.setAttribute("results", pageResults);
        req.setAttribute("totalResults", totalResults);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("compatibleCount", compatibleCount);
        req.setAttribute("incompatibleCount", incompatibleCount);
        req.setAttribute("selectedType", typeFilter);
        req.setAttribute("onlyCompatible", onlyCompatible);

        req.setAttribute("componentTypes", snapshot.componentTypes());
        req.setAttribute("socketOptions", snapshot.socketOptions());
        req.setAttribute("ramTypeOptions", snapshot.ramTypeOptions());
        req.setAttribute("formFactorOptions", snapshot.formFactorOptions());

        req.getRequestDispatcher("/pc_builder.jsp").forward(req, resp);
    }

    private int parseIntOrZero(String value) {
        if (value == null || value.isBlank()) return 0;
        try { return Integer.parseInt(value.trim()); } catch (NumberFormatException e) { return -1; }
    }

    private int parseIntOrDefault(String value, int defaultVal) {
        if (value == null || value.isBlank()) return defaultVal;
        try { return Integer.parseInt(value.trim()); } catch (NumberFormatException e) { return defaultVal; }
    }

    private long parseLongOrDefault(String value, long defaultVal) {
        if (value == null || value.isBlank()) return defaultVal;
        try { return Long.parseLong(value.trim()); } catch (NumberFormatException e) { return defaultVal; }
    }
}
