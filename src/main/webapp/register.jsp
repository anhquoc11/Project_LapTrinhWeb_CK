<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đăng ký tài khoản - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="auth-wrapper">
    <div class="card auth-card">
        <h1 class="auth-title">Tạo tài khoản</h1>
        <p class="auth-subtitle">Đăng ký tài khoản PCShop để mua sắm và lưu đơn hàng.</p>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post">
            <div class="form-group">
                <label class="form-label" for="fullName">Họ và tên</label>
                <input type="text" id="fullName" name="fullName" required
                       value="<c:out value='${requestScope.fullName}'/>"
                       placeholder="Nguyễn Văn A" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${requestScope.email}'/>"
                       placeholder="example@gmail.com" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="phone">Số điện thoại (tùy chọn)</label>
                <input type="tel" id="phone" name="phone"
                       value="<c:out value='${requestScope.phone}'/>"
                       placeholder="09xx xxx xxx" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" required minlength="6"
                       placeholder="Tối thiểu 6 ký tự" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="confirmPassword">Xác nhận mật khẩu</label>
                <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6"
                       placeholder="Nhập lại mật khẩu" class="form-control">
            </div>

            <button type="submit" class="btn btn-primary btn-block">Tạo tài khoản</button>
        </form>

        <div class="auth-footer">
            Đã có tài khoản?
            <a href="${pageContext.request.contextPath}/login" class="auth-link">Đăng nhập</a>
        </div>
    </div>
</div>

<jsp:include page="/includes/footer.jsp"/>
