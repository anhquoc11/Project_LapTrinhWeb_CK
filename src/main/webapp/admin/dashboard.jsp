<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>

<body>
    <div class="admin-wrapper">
        <jsp:include page="/admin/_sidebar.jsp">
            <jsp:param name="active" value="dashboard" />
        </jsp:include>

        <main>
            <h1>Tổng quan hệ thống</h1>
            <hr>

            <section class="stats-section">
                <article>
                    <h3>Doanh thu (Đã giao)</h3>
                    <p>
                        <fmt:formatNumber value="${totalRevenue}" type="currency" currencyCode="VND" />
                    </p>
                </article>

                <article>
                    <h3>Tổng đơn hàng</h3>
                    <p>${totalOrders}</p>
                </article>

                <article>
                    <h3>Đơn chờ xử lý</h3>
                    <p>${pendingOrders}</p>
                </article>

                <article>
                    <h3>Sản phẩm</h3>
                    <p>${totalProducts}</p>
                </article>

                <article>
                    <h3>Danh mục</h3>
                    <p>${totalCategories}</p>
                </article>

                <article>
                    <h3>Người dùng</h3>
                    <p>${totalUsers}</p>
                </article>

                <article>
                    <h3>Voucher</h3>
                    <p>${totalVouchers}</p>
                </article>
            </section>

            <section class="card-box">
                <h2>Đơn hàng gần đây</h2>
                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>Mã đơn</th>
                            <th>Khách hàng ID</th>
                            <th>Ngày tạo</th>
                            <th>Tổng tiền</th>
                            <th>Trạng thái</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty recentOrders}">
                                <tr>
                                    <td colspan="5">Chưa có đơn hàng nào.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="o" items="${recentOrders}">
                                    <tr>
                                        <td>#${o.id}</td>
                                        <td>${o.customerId}</td>
                                        <td>
                                            <fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                        </td>
                                        <td>
                                            <fmt:formatNumber value="${o.calculateTotal()}" type="currency" currencyCode="VND" />
                                        </td>
                                        <td><span class="badge">${o.status}</span></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </section>

            <section class="card-box">
                <h2>Cảnh báo sắp hết hàng (Tồn kho &le; 5)</h2>
                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>SKU</th>
                            <th>Thuộc tính</th>
                            <th>Tồn kho</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty lowStockVariants}">
                                <tr>
                                    <td colspan="4">Không có biến thể nào sắp hết hàng.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="lv" items="${lowStockVariants}">
                                    <tr>
                                        <td><c:out value="${lv.product.name}" /></td>
                                        <td><c:out value="${lv.sku}" /></td>
                                        <td><c:out value="${lv.attributes}" /></td>
                                        <td><span class="badge badge-off">${lv.stockQuantity}</span></td>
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