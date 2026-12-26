<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Danh mục - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>

<body>
    <div class="admin-wrapper">
        <jsp:include page="/admin/_sidebar.jsp">
            <jsp:param name="active" value="categories" />
        </jsp:include>

        <main>
            <h1>Quản lý danh mục</h1>
            <hr>

            <c:if test="${not empty errorMsg}">
                <p class="alert-error"><c:out value="${errorMsg}" /></p>
            </c:if>

            <section class="card-box">
                <h2>${not empty editCategory ? 'Cập nhật danh mục' : 'Thêm danh mục mới'}</h2>

                <form action="${pageContext.request.contextPath}/admin/categories" method="POST">
                    <input type="hidden" name="action" value="saveCategory">

                    <c:if test="${not empty editCategory}">
                        <input type="hidden" name="id" value="${editCategory.id}">
                    </c:if>

                    <p>
                        <label for="name">Tên danh mục</label>
                        <input type="text" id="name" name="name" required
                               value="<c:out value='${editCategory.name}'/>"
                               placeholder="VD: Card màn hình (VGA)">
                    </p>

                    <p>
                        <label for="description">Mô tả</label>
                        <textarea id="description" name="description" rows="2"><c:out value='${editCategory.description}'/></textarea>
                    </p>

                    <button type="submit" class="btn">
                        ${not empty editCategory ? 'Cập nhật' : 'Thêm danh mục'}
                    </button>

                    <c:if test="${not empty editCategory}">
                        <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-outline">Hủy</a>
                    </c:if>
                </form>
            </section>

            <section class="card-box">
                <h2>Danh sách danh mục</h2>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên danh mục</th>
                            <th>Mô tả</th>
                            <th>Hành động</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:choose>
                            <c:when test="${empty categories}">
                                <tr>
                                    <td colspan="4">Chưa có danh mục nào.</td>
                                </tr>
                            </c:when>

                            <c:otherwise>
                                <c:forEach var="cat" items="${categories}">
                                    <tr>
                                        <td>${cat.id}</td>
                                        <td><c:out value="${cat.name}" /></td>
                                        <td><c:out value="${cat.description}" /></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/admin/categories?editId=${cat.id}"
                                               class="btn btn-outline btn-sm">Sửa</a>

                                            <form action="${pageContext.request.contextPath}/admin/categories"
                                                  method="POST"
                                                  onsubmit="return confirm('Xóa danh mục này?');">
                                                <input type="hidden" name="action" value="deleteCategory">
                                                <input type="hidden" name="id" value="${cat.id}">
                                                <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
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
