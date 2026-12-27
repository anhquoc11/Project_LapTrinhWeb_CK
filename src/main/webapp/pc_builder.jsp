<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Kiểm tra tương thích & Tự động Build PC - PCShop"/>
<jsp:include page="/includes/header.jsp"/>

<div class="page-header">
    <h1>Tự động Build PC &amp; Kiểm tra tương thích linh kiện</h1>
    <p>Chọn ngân sách để hệ thống gợi ý cấu hình tối ưu, hoặc nhập thông số máy hiện tại để kiểm tra linh kiện phù hợp.</p>
</div>

<c:if test="${not empty requestScope.error}">
    <div class="alert alert-error"><c:out value="${requestScope.error}"/></div>
</c:if>
<c:if test="${not empty requestScope.success}">
    <div class="alert alert-success"><c:out value="${requestScope.success}"/></div>
</c:if>

<!-- KHỐI 1: TỰ ĐỘNG BUILD PC TỪ DỮ LIỆU 9.889 CẤU HÌNH -->
<div class="card" style="margin-bottom: 28px; border-top: 4px solid var(--primary);">
    <h2 style="margin-bottom: 8px; color: var(--dark);">⚡ Tự động Build PC theo Ngân sách &amp; Nhu cầu</h2>
    <p style="color: var(--text-muted); margin-bottom: 18px; font-size: 0.92rem;">
        Chọn mức ngân sách và tác vụ sử dụng, hệ thống sẽ tự động đề xuất 3 cấu hình tối ưu và tương thích phần cứng 100%.
    </p>

    <form action="${pageContext.request.contextPath}/pc-builder" method="post"
          style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 14px; align-items: end; margin-bottom: 22px;">
        <input type="hidden" name="action" value="autoBuild">

        <div class="form-group" style="margin-bottom: 0;">
            <label class="form-label" for="budget">Ngân sách tối đa (VNĐ)</label>
            <select id="budget" name="budget" class="form-control">
                <option value="11000000" ${budget == 11000000 ? 'selected' : ''}>Dưới 11.000.000 đ</option>
                <option value="13000000" ${budget == 13000000 ? 'selected' : ''}>Dưới 13.000.000 đ</option>
                <option value="15000000" ${budget == 15000000 ? 'selected' : ''}>Dưới 15.000.000 đ</option>
                <option value="18000000" ${budget == 18000000 ? 'selected' : ''}>Dưới 18.000.000 đ (Tất cả mức giá)</option>
            </select>
        </div>

        <div class="form-group" style="margin-bottom: 0;">
            <label class="form-label" for="useCase">Nhu cầu / Tác vụ chính</label>
            <select id="useCase" name="useCase" class="form-control">
                <option value="">Tất cả nhu cầu</option>
                <c:forEach var="uc" items="${useCaseOptions}">
                    <option value="<c:out value='${uc}'/>" ${selectedUseCase == uc ? 'selected' : ''}>
                        <c:out value="${uc}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="form-group" style="margin-bottom: 0;">
            <label class="form-label" for="cpuBrand">Ưu tiên hãng CPU</label>
            <select id="cpuBrand" name="cpuBrand" class="form-control">
                <option value="">Không giới hạn (Intel / AMD)</option>
                <option value="Intel" ${selectedCpuBrand == 'Intel' ? 'selected' : ''}>Đội Xanh (Intel)</option>
                <option value="AMD" ${selectedCpuBrand == 'AMD' ? 'selected' : ''}>Đội Đỏ (AMD)</option>
            </select>
        </div>

        <div>
            <button type="submit" class="btn btn-primary" style="width: 100%; height: 42px;">
                Tự động gợi ý cấu hình
            </button>
        </div>
    </form>

    <c:if test="${not empty recommendedBuilds}">
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 16px;">
            <c:forEach var="b" items="${recommendedBuilds}" varStatus="st">
                <div style="border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px; background: #f8fafc; display: flex; flex-direction: column; justify-content: space-between;">
                    <div>
                        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                            <span style="background: var(--primary); color: #fff; font-size: 0.78rem; padding: 3px 8px; border-radius: 4px; font-weight: 600;">
                                Đề xuất #${st.index + 1} • ${b.buildId}
                            </span>
                            <span style="font-size: 0.8rem; color: var(--success); font-weight: 600;">
                                <c:out value="${b.useCase}"/>
                            </span>
                        </div>

                        <div style="font-size: 1.25rem; font-weight: 700; color: #dc2626; margin-bottom: 12px;">
                            <fmt:formatNumber value="${b.buildPriceVnd}" type="number" groupingUsed="true"/> đ
                        </div>

                        <ul style="list-style: none; padding: 0; margin: 0 0 14px 0; font-size: 0.86rem; line-height: 1.65; color: #334155;">
                            <li><strong>CPU:</strong> ${b.cpuModel} (${b.cpuCores}C/${b.cpuThreads}T)</li>
                            <li><strong>VGA:</strong> ${b.gpuBrand} ${b.gpuModel}</li>
                            <li><strong>Main:</strong> ${b.motherboardBrand} ${b.motherboardChipset} (${b.motherboardModel})</li>
                            <li><strong>RAM:</strong> ${b.ramBrand} ${b.ramSizeGb}GB ${b.ramType} ${b.ramSpeedMhz}MHz</li>
                            <li><strong>Ổ cứng:</strong> ${b.storageType} ${b.storageCapacityGb}GB</li>
                            <li><strong>Nguồn:</strong> ${b.psuBrand} ${b.psuWattage}W</li>
                            <li><strong>Tản nhiệt:</strong> ${b.coolerBrand} (${b.coolerType})</li>
                            <li><strong>Vỏ Case:</strong> ${b.cabinetBrand} (${b.cabinetType})</li>
                        </ul>
                    </div>

                    <form action="${pageContext.request.contextPath}/pc-builder" method="post">
                        <input type="hidden" name="action" value="addBuildToCart">
                        <input type="hidden" name="buildId" value="${b.buildId}">
                        <button type="submit" class="btn btn-primary" style="width: 100%;">
                            🛒 Thêm trọn bộ vào giỏ hàng
                        </button>
                    </form>
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>

<!-- KHỐI 2: Form nhập / lưu cấu hình máy hiện tại -->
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

<!-- KHỐI 3: Bộ lọc & kết quả kiểm tra -->
<div class="card" id="components-section">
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

            <c:if test="${totalPages > 1}">
                <div style="display: flex; flex-wrap: wrap; justify-content: center; align-items: center; gap: 10px; margin-top: 18px;">
                    <c:if test="${currentPage > 1}">
                        <c:url var="prevUrl" value="/pc-builder">
                            <c:param name="page" value="${currentPage - 1}"/>
                            <c:param name="budget" value="${budget}"/>
                            <c:if test="${not empty selectedUseCase}"><c:param name="useCase" value="${selectedUseCase}"/></c:if>
                            <c:if test="${not empty selectedCpuBrand}"><c:param name="cpuBrand" value="${selectedCpuBrand}"/></c:if>
                            <c:if test="${not empty selectedType}"><c:param name="type" value="${selectedType}"/></c:if>
                            <c:if test="${onlyCompatible}"><c:param name="onlyCompatible" value="true"/></c:if>
                        </c:url>
                        <a href="${prevUrl}#components-section" class="btn btn-outline" style="padding: 6px 14px; font-size: 0.88rem;">
                            ← Trang trước
                        </a>
                    </c:if>

                    <span style="font-size: 0.9rem; color: var(--text-muted);">
                        Trang <strong>${currentPage}</strong> / <strong>${totalPages}</strong> (tổng ${totalResults} linh kiện)
                    </span>

                    <c:if test="${currentPage < totalPages}">
                        <c:url var="nextUrl" value="/pc-builder">
                            <c:param name="page" value="${currentPage + 1}"/>
                            <c:param name="budget" value="${budget}"/>
                            <c:if test="${not empty selectedUseCase}"><c:param name="useCase" value="${selectedUseCase}"/></c:if>
                            <c:if test="${not empty selectedCpuBrand}"><c:param name="cpuBrand" value="${selectedCpuBrand}"/></c:if>
                            <c:if test="${not empty selectedType}"><c:param name="type" value="${selectedType}"/></c:if>
                            <c:if test="${onlyCompatible}"><c:param name="onlyCompatible" value="true"/></c:if>
                        </c:url>
                        <a href="${nextUrl}#components-section" class="btn btn-outline" style="padding: 6px 14px; font-size: 0.88rem;">
                            Trang sau →
                        </a>
                    </c:if>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/includes/footer.jsp"/>