<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Quên mật khẩu - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="auth-wrapper">
    <div class="card auth-card">
        <h1 class="auth-title">Quên mật khẩu</h1>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
        </c:if>

        <c:if test="${not empty requestScope.success}">
            <div class="alert alert-success"><c:out value="${requestScope.success}"/></div>
        </c:if>

        <c:choose>
            <c:when test="${requestScope.step == 'reset'}">
                <p class="auth-subtitle">Nhập mã xác nhận đã gửi tới email và đặt mật khẩu mới.</p>

                <form action="${pageContext.request.contextPath}/forgot-password" method="post">
                    <input type="hidden" name="action" value="resetPassword">

                    <div class="form-group">
                        <label class="form-label" for="email">Email</label>
                        <input type="email" id="email" name="email" required readonly
                               value="<c:out value='${requestScope.email}'/>"
                               class="form-control">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="otpCode">Mã xác nhận (6 chữ số)</label>
                        <input type="text" id="otpCode" name="otpCode" required maxlength="6"
                               placeholder="Nhập mã OTP" class="form-control">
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

                    <button type="submit" class="btn btn-primary btn-block">Đặt lại mật khẩu</button>
                </form>

                <form action="${pageContext.request.contextPath}/forgot-password" method="post" style="margin-top: 12px;">
                    <input type="hidden" name="action" value="requestCode">
                    <input type="hidden" name="email" value="<c:out value='${requestScope.email}'/>">
                    <button type="submit" class="btn btn-outline btn-block">Gửi lại mã xác nhận</button>
                </form>
            </c:when>

            <c:otherwise>
                <p class="auth-subtitle">Nhập email tài khoản để nhận mã xác nhận đặt lại mật khẩu.</p>

                <form action="${pageContext.request.contextPath}/forgot-password" method="post">
                    <input type="hidden" name="action" value="requestCode">

                    <div class="form-group">
                        <label class="form-label" for="email">Email</label>
                        <input type="email" id="email" name="email" required
                               value="<c:out value='${requestScope.email}'/>"
                               placeholder="example@gmail.com" class="form-control">
                    </div>

                    <button type="submit" class="btn btn-primary btn-block">Gửi mã xác nhận</button>
                </form>
            </c:otherwise>
        </c:choose>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/login" class="auth-link">← Quay lại đăng nhập</a>
        </div>
    </div>
</div>

<jsp:include page="/includes/footer.jsp"/>
