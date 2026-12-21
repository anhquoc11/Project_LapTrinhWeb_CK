<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh sách sản phẩm - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/catalog.css">
</head>
<body>

<jsp:include page="/includes/header.jsp" />

<main class="page-container">
    <div class="catalog-layout">

        <!-- Sidebar bộ lọc -->
        <aside class="filter-sidebar">
            <h3>Bộ lọc sản phẩm</h3>
            <form action="${pageContext.request.contextPath}/catalog" method="GET">
                <div class="filter-group">
                    <label for="keyword">Từ khóa</label>
                    <input type="text" id="keyword" name="keyword"
                           value="<c:out value='${keyword}'/>"
                           placeholder="Tên sản phẩm, hãng...">
                </div>

                <div class="filter-group">
                    <label for="category">Danh mục</label>
                    <select id="category" name="category">
                        <option value="">-- Tất cả danh mục --</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}"
                                ${selectedCategory == cat.id ? 'selected' : ''}>
                                <c:out value="${cat.name}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="filter-group">
                    <label for="type">Phân loại</label>
                    <select id="type" name="type">
                        <option value="">-- Tất cả --</option>
                        <option value="PCComponent" ${selectedType == 'PCComponent' ? 'selected' : ''}>
                            Linh kiện PC
                        </option>
                        <option value="Peripheral" ${selectedType == 'Peripheral' ? 'selected' : ''}>
                            Thiết bị ngoại vi
                        </option>
                    </select>
                </div>

                <div class="filter-group">
                    <label>Khoảng giá (VNĐ)</label>
                    <div class="price-inputs">
                        <input type="number" name="minPrice" min="0" placeholder="Từ"
                               value="${minPrice}">
                        <input type="number" name="maxPrice" min="0" placeholder="Đến"
                               value="${maxPrice}">
                    </div>
                </div>

                <div class="filter-group">
                    <label for="sort">Sắp xếp</label>
                    <select id="sort" name="sort">
                        <option value="newest" ${selectedSort == 'newest' or empty selectedSort ? 'selected' : ''}>Mới nhất</option>
                        <option value="price_asc" ${selectedSort == 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                        <option value="price_desc" ${selectedSort == 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                        <option value="rating_desc" ${selectedSort == 'rating_desc' ? 'selected' : ''}>Đánh giá cao nhất</option>
                    </select>
                </div>

                <button type="submit" class="btn btn-primary">Áp dụng lọc</button>
                <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline">Xóa bộ lọc</a>
            </form>
        </aside>

        <!-- Danh sách sản phẩm -->
        <section>
            <div class="catalog-header">
                <h2>Sản phẩm</h2>
                <span class="result-count">Tìm thấy ${totalProducts} sản phẩm</span>
            </div>

            <div class="product-grid">
                <c:choose>
                    <c:when test="${empty products}">
                        <div class="empty-state">
                            <p>Không tìm thấy sản phẩm phù hợp với bộ lọc.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="p" items="${products}">
                            <article class="product-card">
                                <div class="product-img-wrap">
                                    <c:choose>
                                        <c:when test="${not empty p.displayImageUrl}">
                                            <img src="${pageContext.request.contextPath}/picture/${p.displayImageUrl}"
                                                 alt="<c:out value='${p.name}'/>">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="https://via.placeholder.com/240x180?text=No+Image"
                                                 alt="No image">
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="product-body">
                                    <span class="product-brand"><c:out value="${p.brand}" /></span>
                                    <a href="${pageContext.request.contextPath}/product?id=${p.id}"
                                       class="product-name">
                                        <c:out value="${p.name}" />
                                    </a>

                                    <c:if test="${not empty p.firstActiveVariant}">
                                        <div class="product-price">
                                            <fmt:formatNumber value="${p.firstActiveVariant.price}" type="number" groupingUsed="true" /> đ
                                        </div>
                                    </c:if>

                                    <a href="${pageContext.request.contextPath}/product?id=${p.id}"
                                       class="btn btn-primary">Xem chi tiết</a>
                                </div>
                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Phân trang -->
            <c:if test="${totalPages > 1}">
                <nav class="pagination" aria-label="Phân trang">
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <span class="active">${i}</span>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/catalog?page=${i}&category=${selectedCategory}&keyword=${keyword}&type=${selectedType}&minPrice=${minPrice}&maxPrice=${maxPrice}&sort=${selectedSort}">
                                    ${i}
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </nav>
            </c:if>
        </section>

    </div>
</main>

<jsp:include page="/includes/footer.jsp" />

</body>
</html>