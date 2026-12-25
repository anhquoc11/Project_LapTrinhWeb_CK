<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Hồ sơ cá nhân - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="page-header">
    <h1>Tài khoản của tôi</h1>
    <p>Quản lý thông tin cá nhân, mật khẩu và lịch sử đơn hàng.</p>
</div>

<div class="split-layout">
    <!-- Cột trái: Thông tin cá nhân -->
    <div class="card">
        <h3 style="margin-bottom: 16px; color: var(--dark);">Thông tin cá nhân</h3>

        <c:if test="${not empty requestScope.profileError}">
            <div class="alert alert-error"><c:out value="${requestScope.profileError}"/></div>
        </c:if>
        <c:if test="${not empty requestScope.profileSuccess}">
            <div class="alert alert-success"><c:out value="${requestScope.profileSuccess}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/profile" method="post">
            <input type="hidden" name="action" value="updateProfile">

            <div class="form-group">
                <label class="form-label" for="email">Email</label>
                <input type="email" id="email" value="<c:out value='${profileUser.email}'/>"
                       readonly class="form-control" style="background: #f1f5f9;">
            </div>

            <div class="form-group">
                <label class="form-label" for="fullName">Họ và tên</label>
                <input type="text" id="fullName" name="fullName" required
                       value="<c:out value='${profileUser.fullName}'/>"
                       class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="phone">Số điện thoại</label>
                <input type="tel" id="phone" name="phone"
                       value="<c:out value='${profileUser.phone}'/>"
                       placeholder="09xx xxx xxx" class="form-control">
            </div>

            <div class="form-group" style="font-size: 0.9rem; color: var(--text-muted);">
                <div>
                    <strong>Vai trò:</strong>
                    <c:choose>
                        <c:when test="${isAdmin}">Quản trị viên</c:when>
                        <c:otherwise>Khách hàng</c:otherwise>
                    </c:choose>
                </div>
                <c:if test="${not isAdmin}">
                    <div>
                        <strong>Ngày đăng ký:</strong>
                        <fmt:formatDate value="${profileUser.registeredAt}" pattern="dd/MM/yyyy HH:mm"/>
                    </div>
                    <div>
                        <strong>Tổng chi tiêu:</strong>
                        <span class="price-text">
                            <fmt:formatNumber value="${profileUser.totalSpent}" type="number" groupingUsed="true"/> đ
                        </span>
                    </div>
                </c:if>
            </div>

            <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
        </form>
    </div>

    <!-- Cột phải: Đổi mật khẩu -->
    <div class="card">
        <h3 style="margin-bottom: 16px; color: var(--dark);">Đổi mật khẩu</h3>

        <c:if test="${not empty requestScope.passwordError}">
            <div class="alert alert-error"><c:out value="${requestScope.passwordError}"/></div>
        </c:if>
        <c:if test="${not empty requestScope.passwordSuccess}">
            <div class="alert alert-success"><c:out value="${requestScope.passwordSuccess}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/profile" method="post">
            <input type="hidden" name="action" value="changePassword">

            <div class="form-group">
                <label class="form-label" for="currentPassword">Mật khẩu hiện tại</label>
                <input type="password" id="currentPassword" name="currentPassword" required
                       placeholder="Nhập mật khẩu hiện tại" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="newPassword">Mật khẩu mới</label>
                <input type="password" id="newPassword" name="newPassword" required minlength="6"
                       placeholder="Tối thiểu 6 ký tự" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="confirmPassword">Xác nhận mật khẩu mới</label>
                <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6"
                       placeholder="Nhập lại mật khẩu mới" class="form-control">
            </div>

            <button type="submit" class="btn btn-outline btn-block">Đổi mật khẩu</button>
        </form>

        <hr class="divider">
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger-soft btn-block">Đăng xuất</a>
    </div>
</div>

<!-- Lịch sử đơn hàng (chỉ hiển thị cho Khách hàng) -->
<c:if test="${not isAdmin}">
    <div class="card" style="margin-top: 24px;">
        <h3 style="margin-bottom: 16px; color: var(--dark);">Lịch sử đơn hàng</h3>

        <c:choose>
            <c:when test="${empty orders}">
                <p style="color: var(--text-muted);">Bạn chưa có đơn hàng nào.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Ngày đặt</th>
                                <th>Người nhận</th>
                                <th>Địa chỉ giao hàng</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="o" items="${orders}">
                                <tr>
                                    <td><strong>#${o.id}</strong></td>
                                    <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    <td>
                                        <div class="product-meta">
                                            <span class="product-name"><c:out value="${o.receiverName}"/></span>
                                            <span class="product-sub"><c:out value="${o.phone}"/></span>
                                        </div>
                                    </td>
                                    <td><c:out value="${o.shippingAddress}"/></td>
                                    <td class="price-text">
                                        <fmt:formatNumber value="${o.totalAmount}" type="number" groupingUsed="true"/> đ
                                    </td>
                                    <td><strong><c:out value="${o.status}"/></strong></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</c:if>

<jsp:include page="/includes/footer.jsp"/>
