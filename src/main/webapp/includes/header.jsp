<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${empty pageTitle ? 'PCShop - Linh kiện máy tính & Build PC' : pageTitle}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css?v=2">
    <c:if test="${not empty extraCss}">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/${extraCss}?v=2">
    </c:if>
</head>
<body>

<header class="site-header">
    <div class="container header-inner">
        <a href="${pageContext.request.contextPath}/index.jsp" class="brand">
            <span class="brand-badge">P</span>
            <span>PCShop</span>
        </a>

        <nav class="nav-links">
            <a href="${pageContext.request.contextPath}/index.jsp">Trang chủ</a>
            <a href="${pageContext.request.contextPath}/catalog">Sản phẩm</a>
            <a href="${pageContext.request.contextPath}/pc-builder">Build PC</a>
            <a href="${pageContext.request.contextPath}/admin/dashboard">Quản trị</a>
        </nav>

        <div class="nav-actions">
            <a href="${pageContext.request.contextPath}/cart" class="cart-link">
                <span>Giỏ hàng</span>
                <span class="cart-badge">${empty sessionScope.cartCount ? 0 : sessionScope.cartCount}</span>
            </a>

            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/profile" class="btn btn-outline">
                        <c:out value="${sessionScope.user.fullName}"/>
                    </a>
                    <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger-soft">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

<main>
    <div class="container">
