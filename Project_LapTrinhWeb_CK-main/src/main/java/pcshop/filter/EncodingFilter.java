package pcshop.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter("/*")
public class EncodingFilter implements Filter {

    private static final String ENCODING = "UTF-8";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        if (req.getCharacterEncoding() == null) {
            req.setCharacterEncoding(ENCODING);
        }

        // Tránh ghi đè Content-Type của file tĩnh (CSS, JS, ảnh)
        String uri = req.getRequestURI();
        if (!uri.endsWith(".css") && !uri.endsWith(".js")
                && !uri.endsWith(".png") && !uri.endsWith(".jpg")
                && !uri.endsWith(".jpeg") && !uri.endsWith(".webp")
                && !uri.endsWith(".ico")) {
            res.setCharacterEncoding(ENCODING);
        }

        chain.doFilter(request, response);
    }
}