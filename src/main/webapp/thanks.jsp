<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Đặt hàng thành công - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="card success-card">
    <div class="success-icon">✓</div>
    <h1 style="font-size:1.6rem; color:var(--dark); margin-bottom:8px;">Đặt hàng thành công!</h1>
    <p style="color:var(--text-muted);">
        Cảm ơn bạn đã tin tưởng mua sắm tại <strong>PCShop</strong>. Chúng tôi sẽ sớm liên hệ xác nhận đơn hàng.
    </p>

    <div class="order-info-box">
        <div class="summary-row">
            <span>Mã đơn hàng</span>
            <strong>#<c:out value="${empty requestScope.order.id ? param.orderId : requestScope.order.id}"/></strong>
        </div>
        <div class="summary-row">
            <span>Trạng thái</span>
            <strong style="color:var(--primary);">Chờ xác nhận</strong>
        </div>
        <c:if test="${not empty requestScope.order.totalAmount}">
            <div class="summary-row" style="margin-bottom:0;">
                <span>Tổng thanh toán</span>
                <strong class="price-text">
                    <fmt:formatNumber value="${requestScope.order.totalAmount}" type="number" groupingUsed="true"/> đ
                </strong>
            </div>
        </c:if>
    </div>

    <div style="display:flex; justify-content:center; gap:12px; flex-wrap:wrap;">
        <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-primary">Về trang chủ</a>
        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline">Tiếp tục xem sản phẩm</a>
    </div>
</div>

<jsp:include page="/includes/footer.jsp"/>
