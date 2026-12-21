package pcshop.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pcshop.business.product.Category;
import pcshop.business.product.Product;
import pcshop.dao.CategoryDAO;
import pcshop.dao.ProductDAO;

import java.io.IOException;
import java.util.List;

@WebServlet("/catalog")
public class CatalogServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String keyword = trimToNull(req.getParameter("keyword"));
        Integer categoryId = parseIntOrNull(req.getParameter("category"));
        String type = trimToNull(req.getParameter("type"));
        if (!"PCComponent".equals(type) && !"Peripheral".equals(type)) {
            type = null;
        }

        String minPriceParam = trimToNull(req.getParameter("minPrice"));
        String maxPriceParam = trimToNull(req.getParameter("maxPrice"));
        Double minPrice = parseDoubleOrNull(minPriceParam);
        Double maxPrice = parseDoubleOrNull(maxPriceParam);
        String sort = trimToNull(req.getParameter("sort"));

        Integer pageParam = parseIntOrNull(req.getParameter("page"));
        int currentPage = (pageParam != null && pageParam > 0) ? pageParam : 1;

        long totalProducts = productDAO.countProducts(keyword, categoryId, type, minPrice, maxPrice);
        int totalPages = (int) Math.ceil((double) totalProducts / PAGE_SIZE);
        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
        }

        List<Product> products = productDAO.findProducts(
                keyword, categoryId, type, minPrice, maxPrice, sort, currentPage, PAGE_SIZE
        );
        List<Category> categories = categoryDAO.findAllActive();

        req.setAttribute("categories", categories);
        req.setAttribute("products", products);
        req.setAttribute("totalProducts", totalProducts);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedCategory", categoryId);
        req.setAttribute("selectedType", type);
        req.setAttribute("selectedSort", sort);
        req.setAttribute("minPrice", minPrice != null ? minPriceParam : null);
        req.setAttribute("maxPrice", maxPrice != null ? maxPriceParam : null);

        req.getRequestDispatcher("/catalog.jsp").forward(req, resp);
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Integer parseIntOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDoubleOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            double val = Double.parseDouble(value.trim());
            return val >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
