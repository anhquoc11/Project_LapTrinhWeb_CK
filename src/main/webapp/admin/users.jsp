
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Người dùng - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>

<body>
    <div class="admin-wrapper">
        <jsp:include page="/admin/_sidebar.jsp">
            <jsp:param name="active" value="users" />
        </jsp:include>

        <main>
            <h1>Quản lý người dùng</h1>
            <hr>

            <c:if test="${not empty errorMsg}">
                <p class="alert-error"><c:out value="${errorMsg}" /></p>
            </c:if>

            <section class="card-box">
                <h2>Danh sách tài khoản</h2>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Họ tên</th>
                            <th>Email</th>
                            <th>Số điện thoại</th>
                            <th>Trạng thái</th>
                            <th>Hành động</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:choose>
                            <c:when test="${empty users}">
                                <tr>
                                    <td colspan="6">Chưa có người dùng nào.</td>
                                </tr>
                            </c:when>

                            <c:otherwise>
                                <c:forEach var="u" items="${users}">
                                    <tr>
                                        <td>${u.id}</td>
                                        <td><c:out value="${u.fullName}" /></td>
                                        <td><c:out value="${u.email}" /></td>
                                        <td><c:out value="${u.phone}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.active}">
                                                    <span class="badge badge-on">Hoạt động</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-off">Đã khóa</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <form action="${pageContext.request.contextPath}/admin/users" method="POST">
                                                <input type="hidden" name="action" value="toggleUserActive">
                                                <input type="hidden" name="userId" value="${u.id}">

                                                <button type="submit" class="btn btn-outline btn-sm">
                                                    ${u.active ? 'Khóa tài khoản' : 'Mở khóa'}
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </section>
        </main>
    </div>
</body>

</html>
