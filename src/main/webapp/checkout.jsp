<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Thanh toán - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="page-header">
    <h1>Thanh toán đơn hàng</h1>
    <p>Hoàn tất thông tin nhận hàng để PCShop tiến hành xác nhận và giao hàng.</p>
</div>

<c:if test="${not empty requestScope.error}">
    <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
</c:if>

<form action="${pageContext.request.contextPath}/checkout" method="post" class="split-layout">
    <div class="card">
        <h3 style="margin-bottom:18px; color:var(--dark);">Thông tin giao hàng</h3>

        <div class="form-group">
            <label class="form-label" for="receiverName">Họ và tên người nhận</label>
            <input type="text" id="receiverName" name="receiverName" required
                   value="<c:out value='${sessionScope.user.fullName}'/>"
                   placeholder="Nguyễn Văn A" class="form-control">
        </div>

        <div class="form-group">
            <label class="form-label" for="phone">Số điện thoại liên hệ</label>
            <input type="tel" id="phone" name="phone" required
                   value="<c:out value='${sessionScope.user.phone}'/>"
                   placeholder="09xx xxx xxx" class="form-control">
        </div>

        <div class="form-group">
            <label class="form-label" for="shippingAddress">Địa chỉ giao hàng chi tiết</label>
            <textarea id="shippingAddress" name="shippingAddress" rows="3" required
                      placeholder="Số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố"
                      class="form-control"><c:out value="${sessionScope.user.address}"/></textarea>
        </div>

        <div class="form-group">
            <label class="form-label" for="note">Ghi chú đơn hàng (tùy chọn)</label>
            <input type="text" id="note" name="note"
                   placeholder="Ví dụ: Giao giờ hành chính, gọi trước khi giao..." class="form-control">
        </div>

        <hr class="divider">

        <h3 style="margin-bottom:14px; color:var(--dark);">Phương thức thanh toán</h3>
        <div class="radio-group">
            <label class="radio-card">
                <input type="radio" name="paymentMethod" value="COD" checked>
                <span><strong>Thanh toán khi nhận hàng (COD)</strong></span>
            </label>
            <label class="radio-card">
                <input type="radio" name="paymentMethod" value="BANK_TRANSFER">
                <span><strong>Chuyển khoản ngân hàng (QR / Internet Banking)</strong></span>
            </label>
        </div>
    </div>

    <div class="card summary-card">
        <h3>Đơn hàng của bạn</h3>

        <c:forEach var="item" items="${sessionScope.cart.items}">
            <div class="summary-row">
                <span><c:out value="${item.product.name}"/> × <strong>${item.quantity}</strong></span>
                <span><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true"/> đ</span>
            </div>
        </c:forEach>

        <hr class="divider">

        <div class="summary-row">
            <span>Tạm tính</span>
            <span><fmt:formatNumber value="${sessionScope.cart.totalAmount}" type="number" groupingUsed="true"/> đ</span>
        </div>

        <c:if test="${not empty sessionScope.discountAmount and sessionScope.discountAmount > 0}">
            <div class="summary-row discount">
                <span>Voucher (<c:out value="${sessionScope.appliedVoucher.code}"/>)</span>
                <span>-<fmt:formatNumber value="${sessionScope.discountAmount}" type="number" groupingUsed="true"/> đ</span>
            </div>
        </c:if>

        <div class="summary-row">
            <span>Phí vận chuyển</span>
            <span><fmt:formatNumber value="${empty requestScope.shippingFee ? 30000 : requestScope.shippingFee}" type="number" groupingUsed="true"/> đ</span>
        </div>

        <div class="summary-total">
            <span>Thanh toán</span>
            <span class="total-value">
                <c:set var="ship" value="${empty requestScope.shippingFee ? 30000 : requestScope.shippingFee}"/>
                <c:set var="disc" value="${empty sessionScope.discountAmount ? 0 : sessionScope.discountAmount}"/>
                <c:set var="grandTotal" value="${sessionScope.cart.totalAmount - disc + ship}"/>
                <fmt:formatNumber value="${grandTotal < 0 ? 0 : grandTotal}" type="number" groupingUsed="true"/> đ
            </span>
        </div>

        <button type="submit" class="btn btn-primary btn-block">Xác nhận đặt hàng</button>
        <a href="${pageContext.request.contextPath}/cart" class="btn btn-outline btn-block" style="margin-top:10px;">
            Quay lại giỏ hàng
        </a>
    </div>
</form>

<jsp:include page="/includes/footer.jsp"/>
