<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Đơn hàng - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>

<body>
    <div class="admin-wrapper">
        <jsp:include page="/admin/_sidebar.jsp">
            <jsp:param name="active" value="orders" />
        </jsp:include>

        <main>
            <h1>Quản lý đơn hàng</h1>
            <hr>

            <c:if test="${not empty errorMsg}">
                <p class="alert-error"><c:out value="${errorMsg}" /></p>
            </c:if>

            <section class="card-box">
                <h2>Danh sách đơn hàng</h2>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>Mã đơn</th>
                            <th>Khách hàng ID</th>
                            <th>Ngày đặt</th>
                            <th>Số sản phẩm</th>
                            <th>Tổng tiền</th>
                            <th>Ghi chú</th>
                            <th>Trạng thái</th>
                            <th>Cập nhật</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:choose>
                            <c:when test="${empty orders}">
                                <tr>
                                    <td colspan="8">Chưa có đơn hàng nào.</td>
                                </tr>
                            </c:when>

                            <c:otherwise>
                                <c:forEach var="o" items="${orders}">
                                    <tr>
                                        <td>#${o.id}</td>
                                        <td>${o.customerId}</td>
                                        <td>
                                            <fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                        </td>
                                        <td>${o.orderItems.size()}</td>
                                        <td>
                                            <fmt:formatNumber value="${o.calculateTotal()}" type="number" groupingUsed="true" /> đ
                                        </td>
                                        <td><c:out value="${o.note}" /></td>
                                        <td><span class="badge">${o.status}</span></td>
                                        <td>
                                            <form action="${pageContext.request.contextPath}/admin/orders" method="POST">
                                                <input type="hidden" name="action" value="updateOrderStatus">
                                                <input type="hidden" name="orderId" value="${o.id}">

                                                <select name="status">
                                                    <c:forEach var="st" items="${statuses}">
                                                        <option value="${st}" ${o.status == st ? 'selected' : ''}>
                                                            ${st}
                                                        </option>
                                                    </c:forEach>
                                                </select>

                                                <button type="submit" class="btn btn-sm">Lưu</button>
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
