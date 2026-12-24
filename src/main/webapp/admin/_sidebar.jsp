<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<aside class="admin-sidebar">
    <h2>PC Shop Admin</h2>
    <a href="${pageContext.request.contextPath}/admin/dashboard"
       class="${param.active == 'dashboard' ? 'active' : ''}">Dashboard</a>
    <a href="${pageContext.request.contextPath}/admin/categories"
       class="${param.active == 'categories' ? 'active' : ''}">Danh mục</a>
    <a href="${pageContext.request.contextPath}/admin/products"
       class="${param.active == 'products' ? 'active' : ''}">Sản phẩm</a>
    <a href="${pageContext.request.contextPath}/admin/orders"
       class="${param.active == 'orders' ? 'active' : ''}">Đơn hàng</a>
    <a href="${pageContext.request.contextPath}/admin/users"
       class="${param.active == 'users' ? 'active' : ''}">Người dùng</a>
    <a href="${pageContext.request.contextPath}/admin/vouchers"
       class="${param.active == 'vouchers' ? 'active' : ''}">Voucher</a>
    <a href="${pageContext.request.contextPath}/catalog" class="back-link">← Về trang bán hàng</a>
    <a href="${pageContext.request.contextPath}/logout" class="back-link">Đăng xuất</a>
</aside>
