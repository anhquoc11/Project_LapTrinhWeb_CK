<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Kiểm tra tương thích PC - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="page-header">
    <h1>Kiểm tra linh kiện tương thích với máy của bạn</h1>
    <p>Nhập thông số máy tính hiện tại để xem linh kiện nào của PCShop lắp vừa và phù hợp với máy bạn.</p>
</div>

<c:if test="${not empty requestScope.error}">
    <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
</c:if>
<c:if test="${not empty requestScope.success}">
    <div class="alert alert-success"><c:out value="${requestScope.success}"/></div>
</c:if>

<!-- Form nhập / lưu cấu hình máy hiện tại -->
<div class="card" style="margin-bottom: 24px;">
    <h3 style="margin-bottom: 16px; color: var(--dark);">Thông số máy tính hiện tại của bạn</h3>

    <form action="${pageContext.request.contextPath}/pc-builder" method="post">
        <input type="hidden" name="action" value="saveConfig">
        <input type="hidden" name="type" value="<c:out value='${selectedType}'/>">
        <c:if test="${onlyCompatible}">
            <input type="hidden" name="onlyCompatible" value="true">
        </c:if>

        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px;">
            <div class="form-group">
                <label class="form-label" for="configName">Tên cấu hình</label>
                <input type="text" id="configName" name="configName"
                       value="<c:out value='${empty userConfig.configName ? "PC của tôi" : userConfig.configName}'/>"
                       placeholder="VD: PC ở nhà" class="form-control">
            </div>

            <div class="form-group">
                <label class="form-label" for="socket">Socket (CPU / Mainboard)</label>
                <input type="text" id="socket" name="socket" list="socketList"
                       value="<c:out value='${userConfig.socket}'/>"
                       placeholder="VD: LGA1700, AM5" class="form-control">
                <datalist id="socketList">
                    <c:forEach var="s" items="${socketOptions}">
                        <option value="<c:out value='${s}'/>"/>
                    </c:forEach>
                </datalist>
            </div>

            <div class="form-group">
                <label class="form-label" for="ramType">Chuẩn RAM</label>
                <input type="text" id="ramType" name="ramType" list="ramTypeList"
                       value="<c:out value='${userConfig.ramType}'/>"
                       placeholder="VD: DDR4, DDR5" class="form-control">
                <datalist id="ramTypeList">
                    <c:forEach var="r" items="${ramTypeOptions}">
                        <option value="<c:out value='${r}'/>"/>
                    </c:forEach>
                </datalist>
            </div>

            <div class="form-group">
                <label class="form-label" for="formFactor">Kích thước (Form Factor)</label>
                <input type="text" id="formFactor" name="formFactor" list="formFactorList"
                       value="<c:out value='${userConfig.formFactor}'/>"
                       placeholder="VD: ATX, mATX, ITX" class="form-control">
                <datalist id="formFactorList">
                    <c:forEach var="f" items="${formFactorOptions}">
                        <option value="<c:out value='${f}'/>"/>
                    </c:forEach>
                </datalist>
            </div>

            <div class="form-group">
                <label class="form-label" for="psuWattage">Công suất nguồn PSU (W)</label>
                <input type="number" id="psuWattage" name="psuWattage" min="0" step="10"
                       value="${userConfig.psuWattage > 0 ? userConfig.psuWattage : ''}"
                       placeholder="VD: 650" class="form-control">
            </div>
        </div>

        <div style="display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
            <button type="submit" class="btn btn-primary">
                ${empty sessionScope.user ? 'Kiểm tra tương thích' : 'Lưu cấu hình & Kiểm tra'}
            </button>
            <c:if test="${empty sessionScope.user}">
                <span style="font-size: 0.86rem; color: var(--text-muted);">
                    (<a href="${pageContext.request.contextPath}/login" class="auth-link">Đăng nhập</a> để lưu cấu hình vào tài khoản)
                </span>
            </c:if>
        </div>
    </form>

    <c:if test="${hasConfig}">
        <form action="${pageContext.request.contextPath}/pc-builder" method="post" style="margin-top: 10px;">
            <input type="hidden" name="action" value="clearConfig">
            <button type="submit" class="btn btn-danger-soft">Xóa thông số máy</button>
        </form>
    </c:if>
</div>

<!-- Bộ lọc & kết quả kiểm tra -->
<div class="card">
    <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 18px;">
        <div>
            <h3 style="color: var(--dark);">Danh sách linh kiện</h3>
            <c:if test="${hasConfig}">
                <p style="font-size: 0.9rem; color: var(--text-muted);">
                    Tương thích: <strong style="color: var(--success);">${compatibleCount}</strong>
                    &nbsp;|&nbsp;
                    Không tương thích: <strong style="color: var(--danger);">${incompatibleCount}</strong>
                </p>
            </c:if>
        </div>

        <form action="${pageContext.request.contextPath}/pc-builder" method="get"
              style="display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
            <select name="type" class="form-control" style="width: auto; min-width: 160px;">
                <option value="">Tất cả loại linh kiện</option>
                <c:forEach var="t" items="${componentTypes}">
                    <option value="<c:out value='${t}'/>" ${selectedType == t ? 'selected' : ''}>
                        <c:out value="${t}"/>
                    </option>
                </c:forEach>
            </select>

            <label class="auth-checkbox">
                <input type="checkbox" name="onlyCompatible" value="true" ${onlyCompatible ? 'checked' : ''}>
                <span>Chỉ hiện linh kiện tương thích</span>
            </label>

            <button type="submit" class="btn btn-outline">Lọc</button>
        </form>
    </div>

    <c:choose>
        <c:when test="${empty results}">
            <p style="color: var(--text-muted);">Không có linh kiện nào phù hợp với bộ lọc hiện tại.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Linh kiện</th>
                            <th>Loại</th>
                            <th>Thông số</th>
                            <th>Giá</th>
                            <th>Tương thích</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${results}">
                            <c:set var="comp" value="${r.component}"/>
                            <c:set var="variant" value="${comp.firstActiveVariant}"/>
                            <tr>
                                <td>
                                    <div class="product-meta">
                                        <a href="${pageContext.request.contextPath}/product?id=${comp.id}" class="product-name"
                                           style="color: var(--primary);">
                                            <c:out value="${comp.name}"/>
                                        </a>
                                        <span class="product-sub"><c:out value="${comp.brand}"/></span>
                                    </div>
                                </td>
                                <td><c:out value="${empty comp.componentType ? '-' : comp.componentType}"/></td>
                                <td style="font-size: 0.85rem; color: var(--text-muted);">
                                    <c:if test="${not empty comp.socket}">
                                        <div>Socket: <strong><c:out value="${comp.socket}"/></strong></div>
                                    </c:if>
                                    <c:if test="${not empty comp.ramType}">
                                        <div>RAM: <strong><c:out value="${comp.ramType}"/></strong></div>
                                    </c:if>
                                    <c:if test="${not empty comp.formFactor}">
                                        <div>Form: <strong><c:out value="${comp.formFactor}"/></strong></div>
                                    </c:if>
                                    <c:if test="${comp.powerConsumptionW > 0}">
                                        <div>Công suất: <strong>${comp.powerConsumptionW}W</strong></div>
                                    </c:if>
                                </td>
                                <td class="price-text">
                                    <fmt:formatNumber value="${comp.price}" type="number" groupingUsed="true"/> đ
                                </td>
                                <td style="font-size: 0.88rem;">
                                    <c:choose>
                                        <c:when test="${not hasConfig}">
                                            <span style="color: var(--text-muted);">Chưa nhập thông số máy</span>
                                        </c:when>
                                        <c:when test="${r.compatible}">
                                            <strong style="color: var(--success);">✓ Tương thích</strong>
                                            <c:forEach var="msg" items="${r.messages}">
                                                <div style="color: var(--text-muted); font-size: 0.82rem;">
                                                    <c:out value="${msg}"/>
                                                </div>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <strong style="color: var(--danger);">✕ Không tương thích</strong>
                                            <c:forEach var="msg" items="${r.messages}">
                                                <div style="color: var(--danger); font-size: 0.82rem;">
                                                    • <c:out value="${msg}"/>
                                                </div>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${variant != null && variant.stockQuantity > 0}">
                                            <form action="${pageContext.request.contextPath}/cart" method="post">
                                                <input type="hidden" name="action" value="add">
                                                <input type="hidden" name="variantId" value="${variant.id}">
                                                <input type="hidden" name="quantity" value="1">
                                                <button type="submit" class="btn btn-outline" style="padding: 6px 12px; font-size: 0.84rem;">
                                                    Thêm vào giỏ
                                                </button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span style="font-size: 0.84rem; color: var(--text-muted);">Hết hàng</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/includes/footer.jsp"/>
