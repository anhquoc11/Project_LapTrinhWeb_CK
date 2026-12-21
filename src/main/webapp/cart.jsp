<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Giỏ hàng - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="page-header">
    <h1>Giỏ hàng của bạn</h1>
    <p>Kiểm tra lại số lượng linh kiện và áp dụng mã ưu đãi trước khi thanh toán.</p>
</div>

<c:if test="${not empty requestScope.message}">
    <div class="alert alert-success"><c:out value="${requestScope.message}"/></div>
</c:if>
<c:if test="${not empty requestScope.error}">
    <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
</c:if>

<c:choose>
    <c:when test="${empty sessionScope.cart or empty sessionScope.cart.items}">
        <div class="card empty-state">
            <h2>Giỏ hàng đang trống</h2>
            <p>Hãy khám phá các linh kiện máy tính chính hãng hoặc tự xây dựng cấu hình PC ngay.</p>
            <div style="display:flex; justify-content:center; gap:12px; flex-wrap:wrap;">
                <a href="${pageContext.request.contextPath}/catalog" class="btn btn-primary">Xem sản phẩm</a>
                <a href="${pageContext.request.contextPath}/pc-builder" class="btn btn-outline">Bắt đầu Build PC</a>
            </div>
        </div>
    </c:when>

    <c:otherwise>
        <div class="split-layout">
            <div class="card table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>Đơn giá</th>
                            <th>Số lượng</th>
                            <th>Thành tiền</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${sessionScope.cart.items}">
                            <tr>
                                <td>
                                    <div class="product-meta">
                                        <span class="product-name"><c:out value="${item.product.name}"/></span>
                                        <span class="product-sub">Mã SP: #<c:out value="${item.product.id}"/></span>
                                    </div>
                                </td>
                                <td class="price-text">
                                    <fmt:formatNumber value="${item.unitPrice > 0 ? item.unitPrice : item.product.price}" type="number" groupingUsed="true"/> đ
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/cart" method="post" class="qty-form">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="variantId" value="${item.productVariantId}">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <input type="number" name="quantity" value="${item.quantity}" min="1" max="99" class="qty-input">
                                        <button type="submit" class="btn btn-outline" style="padding:6px 10px; font-size:0.84rem;">Cập nhật</button>
                                    </form>
                                </td>
                                <td class="price-text">
                                    <fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true"/> đ
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="remove">
                                        <input type="hidden" name="variantId" value="${item.productVariantId}">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <button type="submit" class="btn btn-danger-soft">Xóa</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="card summary-card">
                <h3>Tóm tắt đơn hàng</h3>

                <form action="${pageContext.request.contextPath}/cart" method="post" class="form-group">
                    <input type="hidden" name="action" value="applyVoucher">
                    <label class="form-label" for="voucherCode">Mã giảm giá (Voucher)</label>
                    <div class="voucher-form">
                        <input type="text" id="voucherCode" name="voucherCode"
                               value="<c:out value='${sessionScope.appliedVoucher.code}'/>"
                               placeholder="Nhập mã ưu đãi..." class="form-control">
                        <button type="submit" class="btn btn-outline">Áp dụng</button>
                    </div>
                </form>

                <hr class="divider">

                <div class="summary-row">
                    <span>Tạm tính</span>
                    <span><fmt:formatNumber value="${sessionScope.cart.totalAmount}" type="number" groupingUsed="true"/> đ</span>
                </div>

                <c:if test="${not empty sessionScope.discountAmount and sessionScope.discountAmount > 0}">
                    <div class="summary-row discount">
                        <span>Giảm giá (<c:out value="${sessionScope.appliedVoucher.code}"/>)</span>
                        <span>-<fmt:formatNumber value="${sessionScope.discountAmount}" type="number" groupingUsed="true"/> đ</span>
                    </div>
                </c:if>

                <div class="summary-row">
                    <span>Phí vận chuyển</span>
                    <span>Tính khi thanh toán</span>
                </div>

                <div class="summary-total">
                    <span>Tổng cộng</span>
                    <span class="total-value">
                        <c:set var="finalAmt" value="${sessionScope.cart.totalAmount - (empty sessionScope.discountAmount ? 0 : sessionScope.discountAmount)}"/>
                        <fmt:formatNumber value="${finalAmt < 0 ? 0 : finalAmt}" type="number" groupingUsed="true"/> đ
                    </span>
                </div>

                <a href="${pageContext.request.contextPath}/checkout" class="btn btn-primary btn-block">
                    Tiến hành thanh toán
                </a>
                <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline btn-block" style="margin-top:10px;">
                    Tiếp tục mua sắm
                </a>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/includes/footer.jsp"/>
