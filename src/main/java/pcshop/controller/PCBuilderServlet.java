package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pcshop.business.pcbuilder.CompatibilityResult;
import pcshop.business.pcbuilder.UserPCConfig;
import pcshop.business.product.PCComponent;
import pcshop.business.user.User;
import pcshop.dao.PCConfigDAO;
import pcshop.dao.ProductDAO;
import pcshop.service.PCBuilderService;

import java.io.IOException;
import java.util.List;

@WebServlet("/pc-builder")
public class PCBuilderServlet extends HttpServlet {

    private static final String SESSION_CONFIG_KEY = "myPcConfig";

    private final ProductDAO productDAO = new ProductDAO();
    private final PCConfigDAO pcConfigDAO = new PCConfigDAO();
    private final PCBuilderService pcBuilderService = new PCBuilderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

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

        if ("clearConfig".equals(action)) {
            if (currentUser != null) {
                pcConfigDAO.deleteByUserId(currentUser.getId());
            }
            session.removeAttribute(SESSION_CONFIG_KEY);
            req.setAttribute("success", "Đã xóa thông số máy hiện tại.");
            renderPage(req, resp, null);
            return;
        }

        String configName = req.getParameter("configName");
        String socket = req.getParameter("socket");
        String ramType = req.getParameter("ramType");
        String formFactor = req.getParameter("formFactor");
        int psuWattage = parseIntOrZero(req.getParameter("psuWattage"));

        UserPCConfig userConfig = loadCurrentConfig(req);
        try {
            if (currentUser != null) {
                userConfig = pcBuilderService.saveConfigForUser(
                        currentUser.getId(), configName, socket, ramType, formFactor, psuWattage);
                session.setAttribute(SESSION_CONFIG_KEY, userConfig);
                req.setAttribute("success", "Đã lưu cấu hình máy của bạn và kiểm tra tương thích.");
            } else {
                userConfig = pcBuilderService.buildConfig(configName, socket, ramType, formFactor, psuWattage);
                session.setAttribute(SESSION_CONFIG_KEY, userConfig);
                req.setAttribute("success", "Đã áp dụng cấu hình tạm để kiểm tra (đăng nhập để lưu vào tài khoản).");
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        renderPage(req, resp, userConfig);
    }

    private UserPCConfig loadCurrentConfig(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            UserPCConfig dbConfig = pcConfigDAO.findByUserId(currentUser.getId());
            if (dbConfig != null) {
                session.setAttribute(SESSION_CONFIG_KEY, dbConfig);
                return dbConfig;
            }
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

        List<PCComponent> allComponents = productDAO.findAllActiveComponents();
        List<CompatibilityResult> allResults =
                pcBuilderService.evaluateComponents(allComponents, userConfig, typeFilter, false);
        List<CompatibilityResult> results = onlyCompatible
                ? pcBuilderService.evaluateComponents(allComponents, userConfig, typeFilter, true)
                : allResults;

        int compatibleCount = 0;
        int incompatibleCount = 0;
        for (CompatibilityResult r : allResults) {
            if (r.isCompatible()) {
                compatibleCount++;
            } else {
                incompatibleCount++;
            }
        }

        req.setAttribute("userConfig", userConfig);
        req.setAttribute("hasConfig", userConfig != null && userConfig.hasAnySpec());
        req.setAttribute("results", results);
        req.setAttribute("compatibleCount", compatibleCount);
        req.setAttribute("incompatibleCount", incompatibleCount);
        req.setAttribute("selectedType", typeFilter);
        req.setAttribute("onlyCompatible", onlyCompatible);

        req.setAttribute("componentTypes", pcBuilderService.collectDistinctComponentTypes(allComponents));
        req.setAttribute("socketOptions", pcBuilderService.collectDistinctSockets(allComponents));
        req.setAttribute("ramTypeOptions", pcBuilderService.collectDistinctRamTypes(allComponents));
        req.setAttribute("formFactorOptions", pcBuilderService.collectDistinctFormFactors(allComponents));

        req.getRequestDispatcher("/pc_builder.jsp").forward(req, resp);
    }

    private int parseIntOrZero(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
