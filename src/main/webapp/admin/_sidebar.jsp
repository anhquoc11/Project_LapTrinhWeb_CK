<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<nav class="admin-sidebar">
    <h2>PC Shop Admin</h2>
    <hr>
    <a href="/PCShop/admin/dashboard"
       class="${param.active == 'dashboard' ? 'active' : ''}">Dashboard</a>
    <a href="/PCShop/admin/categories"
       class="${param.active == 'categories' ? 'active' : ''}">Danh mục</a>
    <a href="/PCShop/admin/products"
       class="${param.active == 'products' ? 'active' : ''}">Sản phẩm</a>
    <a href="/PCShop/admin/orders"
       class="${param.active == 'orders' ? 'active' : ''}">Đơn hàng</a>
    <a href="/PCShop/admin/users"
       class="${param.active == 'users' ? 'active' : ''}">Người dùng</a>
    <a href="/PCShop/admin/vouchers"
       class="${param.active == 'vouchers' ? 'active' : ''}">Voucher</a>
    <a href="/PCShop/logout" class="back-link">Đăng xuất</a>
</nav>
