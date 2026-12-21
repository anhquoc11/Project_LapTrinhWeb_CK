<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${product.name}" /> - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/catalog.css">
</head>
<body>

<jsp:include page="/includes/header.jsp" />

<main class="page-container">
    <div class="breadcrumb">
        <a href="${pageContext.request.contextPath}/index.jsp">Trang chủ</a> /
        <a href="${pageContext.request.contextPath}/catalog">Sản phẩm</a> /
        <span><c:out value="${product.name}" /></span>
    </div>

    <!-- Thông tin chính -->
    <section class="detail-grid">
        <div class="detail-image-box">
            <c:choose>
                <c:when test="${not empty product.displayImageUrl}">
                    <img src="${pageContext.request.contextPath}/picture/${product.displayImageUrl}"
                         alt="<c:out value='${product.name}'/>">
                    <c:if test="${not empty product.firstActiveVariant}">
                        <div class="thumb-list">
                            <c:forEach var="img" items="${product.firstActiveVariant.productImages}">
                                <img src="${pageContext.request.contextPath}/picture/${img.imageUrl}" alt="Thumbnail">
                            </c:forEach>
                        </div>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <img src="https://via.placeholder.com/360x300?text=No+Image" alt="No image">
                </c:otherwise>
            </c:choose>
        </div>

        <div class="detail-info">
            <span class="product-brand"><c:out value="${product.brand}" /></span>
            <h1><c:out value="${product.name}" /></h1>

            <div class="rating-summary">
                ★ <fmt:formatNumber value="${avgRating}" maxFractionDigits="1" /> / 5
                <span style="color: #6b7280; font-weight: 400;">(${reviewCount} đánh giá)</span>
            </div>

            <p><c:out value="${product.description}" /></p>

            <h3>Các phiên bản (Variants)</h3>
            <table class="variant-table">
                <thead>
                    <tr>
                        <th>SKU</th>
                        <th>Thuộc tính</th>
                        <th>Bảo hành</th>
                        <th>Tồn kho</th>
                        <th>Giá</th>
                        <th>Trạng thái</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="v" items="${product.variants}">
                        <tr>
                            <td><c:out value="${v.sku}" /></td>
                            <td><c:out value="${v.attributes}" /></td>
                            <td>${v.warrantyMonths} tháng</td>
                            <td>${v.stockQuantity}</td>
                            <td style="color:#dc2626; font-weight:700;">
                                <fmt:formatNumber value="${v.price}" type="number" groupingUsed="true" /> đ
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${!v.active}">
                                        <span class="badge-inactive">Ngừng kinh doanh</span>
                                    </c:when>
                                    <c:when test="${v.inStock}">
                                        <span class="badge-active">Còn hàng</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-inactive">Hết hàng</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${v.inStock}">
                                    <form action="${pageContext.request.contextPath}/cart" method="POST">
                                        <input type="hidden" name="action" value="add">
                                        <input type="hidden" name="variantId" value="${v.id}">
                                        <button type="submit" class="btn btn-primary" style="padding:6px 10px; width:auto;">
                                            Thêm giỏ hàng
                                        </button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Thông số kỹ thuật -->
    <section class="detail-section">
        <h2>Thông số kỹ thuật</h2>
        <p><c:out value="${product.specifications}" /></p>

        <c:if test="${product.productType == 'PCComponent'}">
            <table class="variant-table" style="margin-top:12px;">
                <tbody>
                    <c:if test="${not empty product.componentType}">
                        <tr><th style="width:200px;">Loại linh kiện</th><td><c:out value="${product.componentType}" /></td></tr>
                    </c:if>
                    <c:if test="${not empty product.socket}">
                        <tr><th style="width:200px;">Socket</th><td><c:out value="${product.socket}" /></td></tr>
                    </c:if>
                    <c:if test="${not empty product.ramType}">
                        <tr><th style="width:200px;">Chuẩn RAM / VRAM</th><td><c:out value="${product.ramType}" /></td></tr>
                    </c:if>
                    <c:if test="${not empty product.formFactor}">
                        <tr><th style="width:200px;">Form Factor</th><td><c:out value="${product.formFactor}" /></td></tr>
                    </c:if>
                    <c:if test="${product.powerConsumptionW > 0}">
                        <tr><th style="width:200px;">Công suất tiêu thụ</th><td>${product.powerConsumptionW} W</td></tr>
                    </c:if>
                </tbody>
            </table>
        </c:if>

        <c:if test="${product.productType == 'Peripheral'}">
            <table class="variant-table" style="margin-top:12px;">
                <tbody>
                    <c:if test="${not empty product.connectionType}">
                        <tr><th style="width:200px;">Chuẩn kết nối</th><td><c:out value="${product.connectionType}" /></td></tr>
                    </c:if>
                    <c:if test="${not empty product.supportedOS}">
                        <tr><th style="width:200px;">Hệ điều hành hỗ trợ</th><td><c:out value="${product.supportedOS}" /></td></tr>
                    </c:if>
                </tbody>
            </table>
        </c:if>
    </section>

    <!-- Đánh giá -->
    <section class="detail-section">
        <h2>Đánh giá từ khách hàng</h2>

        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <form action="${pageContext.request.contextPath}/product" method="POST" class="review-form">
                    <input type="hidden" name="productId" value="${product.id}">

                    <label for="rating">Chấm điểm:</label>
                    <select id="rating" name="rating" required>
                        <option value="5">5 sao - Rất tốt</option>
                        <option value="4">4 sao - Tốt</option>
                        <option value="3">3 sao - Bình thường</option>
                        <option value="2">2 sao - Tệ</option>
                        <option value="1">1 sao - Rất tệ</option>
                    </select>

                    <label for="comment">Nhận xét:</label>
                    <textarea id="comment" name="comment" rows="3" required
                              placeholder="Chia sẻ trải nghiệm của bạn về sản phẩm..."></textarea>

                    <button type="submit" class="btn btn-primary" style="width:auto;">Gửi đánh giá</button>
                </form>
            </c:when>
            <c:otherwise>
                <p>Vui lòng <a href="${pageContext.request.contextPath}/login.jsp">đăng nhập</a> để viết đánh giá.</p>
            </c:otherwise>
        </c:choose>

        <div style="margin-top: 20px;">
            <c:choose>
                <c:when test="${empty reviews}">
                    <p style="color:#6b7280;">Chưa có đánh giá nào cho sản phẩm này.</p>
                </c:when>
                <c:otherwise>
                    <c:forEach var="r" items="${reviews}">
                        <div class="review-item">
                            <div class="review-meta">
                                <strong>Khách hàng #${r.customerId} — <span style="color:#f59e0b;">${r.rating} ★</span></strong>
                                <span><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span>
                            </div>
                            <p style="margin:0;"><c:out value="${r.comment}" /></p>
                            <c:if test="${not empty sessionScope.user and sessionScope.user.id == r.customerId}">
                                <div style="margin-top:8px; display:flex; gap:8px; flex-wrap:wrap; align-items:center;">
                                    <form action="${pageContext.request.contextPath}/product" method="POST" style="display:inline-flex; gap:6px; align-items:center;">
                                        <input type="hidden" name="action" value="updateReview">
                                        <input type="hidden" name="productId" value="${product.id}">
                                        <input type="hidden" name="reviewId" value="${r.id}">
                                        <select name="rating" style="padding:4px;">
                                            <c:forEach begin="1" end="5" var="star">
                                                <option value="${star}" ${r.rating == star ? 'selected' : ''}>${star} ★</option>
                                            </c:forEach>
                                        </select>
                                        <input type="text" name="comment" value="<c:out value='${r.comment}'/>" required style="padding:4px 8px;">
                                        <button type="submit" class="btn btn-outline" style="width:auto; margin:0; padding:4px 10px;">Sửa</button>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/product" method="POST" style="display:inline;" onsubmit="return confirm('Xóa đánh giá này?');">
                                        <input type="hidden" name="action" value="deleteReview">
                                        <input type="hidden" name="productId" value="${product.id}">
                                        <input type="hidden" name="reviewId" value="${r.id}">
                                        <button type="submit" class="btn btn-outline" style="width:auto; margin:0; padding:4px 10px; color:#b91c1c; border-color:#b91c1c;">Xóa</button>
                                    </form>
                                </div>
                            </c:if>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>

<jsp:include page="/includes/footer.jsp" />

</body>
</html>