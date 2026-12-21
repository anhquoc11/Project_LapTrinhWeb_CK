<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="PCShop - Linh kiện máy tính & Build PC"/>
<jsp:include page="/includes/header.jsp"/>

<section class="hero">
    <div>
        <span class="hero-tag">Chính hãng • Bảo hành tận nơi</span>
        <h1>Xây dựng dàn PC mơ ước của bạn</h1>
        <p>
            Linh kiện máy tính thế hệ mới, giá cạnh tranh, tích hợp công cụ PC Builder
            tự động kiểm tra tương thích socket CPU, chuẩn RAM và công suất nguồn (W).
        </p>
        <div class="hero-actions">
            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-white">Khám phá sản phẩm</a>
            <a href="${pageContext.request.contextPath}/pc-builder" class="btn btn-glass">Bắt đầu Build PC</a>
        </div>
    </div>

    <div class="hero-panel">
        <div class="stat-row">
            <span class="stat-label">Linh kiện sẵn kho</span>
            <span class="stat-value">100+ mẫu</span>
        </div>
        <div class="stat-row">
            <span class="stat-label">Kiểm tra tương thích</span>
            <span class="stat-value">Tự động 100%</span>
        </div>
        <div class="stat-row">
            <span class="stat-label">Ưu đãi Voucher</span>
            <span class="stat-value">Giảm tới 20%</span>
        </div>
    </div>
</section>

<div class="section-header">
    <h2>Danh mục nổi bật</h2>
    <a href="${pageContext.request.contextPath}/catalog" class="section-link">Xem tất cả →</a>
</div>

<section class="category-grid">
    <a href="${pageContext.request.contextPath}/catalog?type=PCComponent" class="category-card">
        <div class="cat-icon">CPU</div>
        <h3>Vi xử lý</h3>
        <p>Intel Core &amp; AMD Ryzen đa nhân hiệu năng cao</p>
    </a>
    <a href="${pageContext.request.contextPath}/catalog?type=PCComponent" class="category-card">
        <div class="cat-icon">VGA</div>
        <h3>Card đồ họa</h3>
        <p>NVIDIA RTX &amp; AMD Radeon chiến game, đồ họa</p>
    </a>
    <a href="${pageContext.request.contextPath}/catalog?type=PCComponent" class="category-card">
        <div class="cat-icon">RAM</div>
        <h3>Bộ nhớ trong</h3>
        <p>DDR4 &amp; DDR5 tốc độ cao, tản nhiệt đẹp mắt</p>
    </a>
    <a href="${pageContext.request.contextPath}/catalog?type=Peripheral" class="category-card">
        <div class="cat-icon">GEAR</div>
        <h3>Thiết bị ngoại vi</h3>
        <p>Bàn phím cơ, chuột gaming, tai nghe chính hãng</p>
    </a>
</section>

<div class="section-header">
    <h2>Vì sao chọn PCShop?</h2>
</div>

<section class="feature-grid">
    <div class="feature-card">
        <h3>Kiểm tra tương thích tự động</h3>
        <p>Chọn CPU, Mainboard, RAM, Case — hệ thống tự cảnh báo ngay nếu lệch socket hoặc chuẩn kích thước.</p>
    </div>
    <div class="feature-card">
        <h3>Ưu đãi Voucher linh hoạt</h3>
        <p>Áp dụng mã giảm giá sản phẩm và mã miễn phí vận chuyển ngay tại bước thanh toán.</p>
    </div>
    <div class="feature-card">
        <h3>Theo dõi đơn hàng dễ dàng</h3>
        <p>Quản lý địa chỉ giao hàng, xem lại lịch sử đơn và tích lũy hạng thành viên trực tuyến.</p>
    </div>
</section>

<jsp:include page="/includes/footer.jsp"/>
