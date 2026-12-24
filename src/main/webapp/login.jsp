<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="auth-wrapper">
    <div class="card auth-card">
        <h1 class="auth-title">Đăng nhập</h1>
        <p class="auth-subtitle">Đăng nhập tài khoản PCShop để tiếp tục mua sắm.</p>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
        </c:if>

        <c:if test="${not empty requestScope.success}">
            <div class="alert alert-success"><c:out value="${requestScope.success}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="form-group">
                <label class="form-label" for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${requestScope.email}'/>"
                       placeholder="example@gmail.com" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" required
                       placeholder="Nhập mật khẩu" class="form-control">
            </div>

            <div class="auth-options">
                <label class="auth-checkbox">
                    <input type="checkbox" name="rememberMe" <c:if test="${requestScope.rememberMe}">checked</c:if>>
                    <span>Ghi nhớ email</span>
                </label>
                <a href="${pageContext.request.contextPath}/forgot-password" class="auth-link">Quên mật khẩu?</a>
            </div>

            <button type="submit" class="btn btn-primary btn-block">Đăng nhập</button>
        </form>

        <div class="auth-footer">
            Chưa có tài khoản?
            <a href="${pageContext.request.contextPath}/register" class="auth-link">Đăng ký ngay</a>
        </div>
    </div>
</div>

<jsp:include page="/includes/footer.jsp"/>