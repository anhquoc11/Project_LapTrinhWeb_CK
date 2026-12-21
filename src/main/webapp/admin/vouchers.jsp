<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý Voucher - PC Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
<div class="admin-wrapper">
    <jsp:include page="/admin/_sidebar.jsp">
        <jsp:param name="active" value="vouchers" />
    </jsp:include>

    <main class="admin-main">
        <div class="admin-header">
            <h1>Quản lý Voucher</h1>
        </div>

        <c:if test="${not empty errorMsg}">
            <div class="alert-error"><c:out value="${errorMsg}" /></div>
        </c:if>

        <c:if test="${not empty editVoucher}">
            <section class="card-box" style="border: 2px solid #2563eb;">
                <h2>Chỉnh sửa Voucher #${editVoucher.id} — <c:out value="${editVoucher.code}" /> (${editVoucher.voucherType})</h2>
                <form action="${pageContext.request.contextPath}/admin/vouchers" method="POST">
                    <input type="hidden" name="action" value="updateVoucher">
                    <input type="hidden" name="voucherId" value="${editVoucher.id}">

                    <div class="form-grid">
                        <div class="form-group">
                            <label for="evCode">Mã Voucher</label>
                            <input type="text" id="evCode" name="code" required value="<c:out value='${editVoucher.code}'/>">
                        </div>
                        <div class="form-group">
                            <label for="evDiscountType">Kiểu giảm</label>
                            <select id="evDiscountType" name="discountType">
                                <option value="PERCENT" ${editVoucher.discountType == 'PERCENT' ? 'selected' : ''}>Phần trăm (%)</option>
                                <option value="FIXED" ${editVoucher.discountType == 'FIXED' ? 'selected' : ''}>Số tiền cố định (VNĐ)</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="evDiscount">Mức giảm</label>
                            <input type="number" id="evDiscount" name="discount" step="0.01" min="0" required value="${editVoucher.discount}">
                        </div>
                        <div class="form-group">
                            <label for="evMaxDiscount">Giảm tối đa (VNĐ)</label>
                            <input type="number" id="evMaxDiscount" name="maxDiscount" step="0.01" min="0" value="${editVoucher.maxDiscount}">
                        </div>
                        <div class="form-group">
                            <label for="evUsageLimit">Giới hạn lượt dùng</label>
                            <input type="number" id="evUsageLimit" name="usageLimit" min="1" required value="${editVoucher.usageLimit}">
                        </div>
                        <div class="form-group">
                            <label>Hạng khách hàng áp dụng</label>
                            <div class="checkbox-row">
                                <c:forEach var="r" items="${ranks}">
                                    <label>
                                        <input type="checkbox" name="ranks" value="${r}" ${editVoucher.rank.contains(r) ? 'checked' : ''}> ${r}
                                    </label>
                                </c:forEach>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="evStartDate">Ngày bắt đầu</label>
                            <input type="date" id="evStartDate" name="startDate" required value="<fmt:formatDate value='${editVoucher.startDate}' pattern='yyyy-MM-dd' />">
                        </div>
                        <div class="form-group">
                            <label for="evEndDate">Ngày kết thúc</label>
                            <input type="date" id="evEndDate" name="endDate" required value="<fmt:formatDate value='${editVoucher.endDate}' pattern='yyyy-MM-dd' />">
                        </div>
                    </div>

                    <c:if test="${editVoucher.voucherType == 'ProductVoucher'}">
                        <div class="form-grid">
                            <div class="form-group">
                                <label for="evMinOrder">Giá trị đơn tối thiểu (VNĐ)</label>
                                <input type="number" id="evMinOrder" name="minOrderValue" min="0" value="${editVoucher.minOrderValue}">
                            </div>
                            <div class="form-group">
                                <label>Phạm vi áp dụng</label>
                                <div class="checkbox-row">
                                    <label>
                                        <input type="checkbox" name="forAll" ${editVoucher.forAll ? 'checked' : ''}>
                                        Áp dụng cho tất cả sản phẩm
                                    </label>
                                </div>
                            </div>
                        </div>
                    </c:if>

                    <c:if test="${editVoucher.voucherType == 'ShippingVoucher'}">
                        <div class="form-grid">
                            <div class="form-group full">
                                <label for="evProvinces">Tỉnh/Thành áp dụng (cách nhau bằng dấu phẩy)</label>
                                <input type="text" id="evProvinces" name="applicableProvinces"
                                       value="<c:forEach var='prov' items='${editVoucher.applicableProvinces}' varStatus='st'>${prov}${!st.last ? ', ' : ''}</c:forEach>">
                            </div>
                        </div>
                    </c:if>

                    <button type="submit" class="btn">Lưu Voucher</button>
                    <a href="${pageContext.request.contextPath}/admin/vouchers" class="btn btn-outline">Hủy</a>
                </form>
            </section>
        </c:if>

        <section class="card-box">
            <h2>Tạo Voucher mới</h2>
            <form action="${pageContext.request.contextPath}/admin/vouchers" method="POST">
                <input type="hidden" name="action" value="addVoucher">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="voucherType">Loại Voucher</label>
                        <select id="voucherType" name="voucherType" onchange="toggleVoucherType()">
                            <option value="ProductVoucher">Giảm giá sản phẩm (ProductVoucher)</option>
                            <option value="ShippingVoucher">Hỗ trợ vận chuyển (ShippingVoucher)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="code">Mã Voucher</label>
                        <input type="text" id="code" name="code" required placeholder="VD: PC2026">
                    </div>
                    <div class="form-group">
                        <label for="discountType">Kiểu giảm</label>
                        <select id="discountType" name="discountType">
                            <option value="PERCENT">Phần trăm (%)</option>
                            <option value="FIXED">Số tiền cố định (VNĐ)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="discount">Mức giảm</label>
                        <input type="number" id="discount" name="discount" step="0.01" min="0" required>
                    </div>
                    <div class="form-group">
                        <label for="maxDiscount">Giảm tối đa (VNĐ)</label>
                        <input type="number" id="maxDiscount" name="maxDiscount" step="0.01" min="0" value="0">
                    </div>
                    <div class="form-group">
                        <label for="usageLimit">Giới hạn lượt dùng</label>
                        <input type="number" id="usageLimit" name="usageLimit" min="1" value="100" required>
                    </div>
                    <div class="form-group">
                        <label>Hạng khách hàng áp dụng</label>
                        <div class="checkbox-row">
                            <c:forEach var="r" items="${ranks}">
                                <label>
                                    <input type="checkbox" name="ranks" value="${r}" checked> ${r}
                                </label>
                            </c:forEach>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="startDate">Ngày bắt đầu</label>
                        <input type="date" id="startDate" name="startDate" required>
                    </div>
                    <div class="form-group">
                        <label for="endDate">Ngày kết thúc</label>
                        <input type="date" id="endDate" name="endDate" required>
                    </div>
                </div>

                <!-- Điều kiện ProductVoucher -->
                <div id="productVoucherFields" class="form-grid">
                    <div class="form-group">
                        <label for="minOrderValue">Giá trị đơn tối thiểu (VNĐ)</label>
                        <input type="number" id="minOrderValue" name="minOrderValue" min="0" value="0">
                    </div>
                    <div class="form-group">
                        <label>Phạm vi áp dụng</label>
                        <div class="checkbox-row">
                            <label>
                                <input type="checkbox" id="forAll" name="forAll" checked onchange="toggleProductScope()">
                                Áp dụng cho tất cả sản phẩm
                            </label>
                        </div>
                    </div>
                    <div id="specificProductsBox" class="form-group full" style="display:none;">
                        <label for="productIds">Chọn sản phẩm áp dụng (giữ Ctrl để chọn nhiều)</label>
                        <select id="productIds" name="productIds" multiple size="4">
                            <c:forEach var="p" items="${products}">
                                <option value="${p.id}">#${p.id} - <c:out value="${p.name}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <!-- Điều kiện ShippingVoucher -->
                <div id="shippingVoucherFields" class="form-grid" style="display:none;">
                    <div class="form-group full">
                        <label for="applicableProvinces">Tỉnh/Thành áp dụng (cách nhau bằng dấu phẩy)</label>
                        <input type="text" id="applicableProvinces" name="applicableProvinces"
                               placeholder="VD: Hồ Chí Minh, Hà Nội, Đà Nẵng">
                    </div>
                </div>

                <button type="submit" class="btn">Tạo Voucher</button>
            </form>
        </section>

        <section class="card-box">
            <h2>Danh sách Voucher</h2>
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Mã</th>
                        <th>Giảm</th>
                        <th>Tối đa</th>
                        <th>Đã dùng / Giới hạn</th>
                        <th>Thời hạn</th>
                        <th>Hạng áp dụng</th>
                        <th>Trạng thái</th>
                        <th>Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty vouchers}">
                            <tr><td colspan="9">Chưa có voucher nào.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="v" items="${vouchers}">
                                <tr>
                                    <td>${v.id}</td>
                                    <td><strong><c:out value="${v.code}" /></strong></td>
                                    <td>
                                        ${v.discount}
                                        ${v.discountType == 'PERCENT' ? '%' : ' đ'}
                                    </td>
                                    <td><fmt:formatNumber value="${v.maxDiscount}" type="number" groupingUsed="true" /> đ</td>
                                    <td>${v.usedCount} / ${v.usageLimit}</td>
                                    <td>
                                        <fmt:formatDate value="${v.startDate}" pattern="dd/MM/yyyy" /> -
                                        <fmt:formatDate value="${v.endDate}" pattern="dd/MM/yyyy" />
                                    </td>
                                    <td>${v.rank}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${v.active}">
                                                <span class="badge badge-on">Đang bật</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-off">Đã tắt</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/admin/vouchers?editVoucherId=${v.id}"
                                           class="btn btn-outline btn-sm">Sửa</a>
                                        <form action="${pageContext.request.contextPath}/admin/vouchers" method="POST" class="inline-form">
                                            <input type="hidden" name="action" value="toggleVoucherActive">
                                            <input type="hidden" name="voucherId" value="${v.id}">
                                            <button type="submit" class="btn btn-outline btn-sm">
                                                ${v.active ? 'Tắt' : 'Bật'}
                                            </button>
                                        </form>
                                        <form action="${pageContext.request.contextPath}/admin/vouchers" method="POST"
                                              class="inline-form" onsubmit="return confirm('Xóa voucher này?');">
                                            <input type="hidden" name="action" value="deleteVoucher">
                                            <input type="hidden" name="voucherId" value="${v.id}">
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

<script>
    function toggleVoucherType() {
        var type = document.getElementById('voucherType').value;
        document.getElementById('productVoucherFields').style.display = (type === 'ProductVoucher') ? 'grid' : 'none';
        document.getElementById('shippingVoucherFields').style.display = (type === 'ShippingVoucher') ? 'grid' : 'none';
    }
    function toggleProductScope() {
        var forAll = document.getElementById('forAll').checked;
        document.getElementById('specificProductsBox').style.display = forAll ? 'none' : 'flex';
    }
</script>
</body>
</html>
