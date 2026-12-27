package pcshop.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pcshop.dao.DBUtil;

import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

@WebListener
public class DataSeederListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/pcshop");

            // BƯỚC 1: Kiểm tra và xóa bảng cũ (Đóng kết nối xong mới gọi Hibernate để tránh kẹt lock!)
            boolean needReseed = true;
            try (Connection conn = ds.getConnection()) {
                if (hasColumn(conn, "pc_builds", "use_case") && hasColumn(conn, "pc_builds", "build_price_vnd")) {
                    try (Statement st = conn.createStatement();
                         ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pc_builds WHERE build_price_vnd > 0")) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            needReseed = false;
                        }
                    }
                }
                if (needReseed) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("DROP TABLE IF EXISTS pc_builds CASCADE");
                    }
                }
            } // <-- Kết nối đóng hoàn toàn tại đây, không giữ lock

            if (!needReseed) {
                System.out.println("[Seeder] Bảng pc_builds đã có dữ liệu chuẩn VNĐ, bỏ qua import.");
                return;
            }

            // BƯỚC 2: Kích hoạt Hibernate tạo lại bảng pc_builds chuẩn
            DBUtil.getEntityManager().close();
            System.out.println("[Seeder] Bắt đầu đọc CSV và nạp dữ liệu...");

            InputStream is = getClass().getClassLoader().getResourceAsStream("Data/Pc_build_data_clean.csv");
            if (is == null) {
                is = getClass().getClassLoader().getResourceAsStream("Data/Pc_build_data_clean_2.csv");
            }
            if (is == null) {
                System.err.println("[Seeder] LỖI: Không tìm thấy file CSV trong src/main/resources/data/");
                return;
            }

            Map<String, PartInfo> uniqueParts = new LinkedHashMap<>();

            String insertBuildSql = """
                INSERT INTO pc_builds (
                    build_id, use_case, build_price_vnd, assembly_fee,
                    cpu_brand, cpu_model, cpu_cores, cpu_threads,
                    gpu_brand, gpu_model,
                    motherboard_brand, motherboard_chipset, motherboard_model,
                    ram_brand, ram_type, ram_size_gb, ram_speed_mhz,
                    storage_type, storage_capacity_gb,
                    psu_brand, psu_wattage,
                    cooler_brand, cooler_type,
                    cabinet_brand, cabinet_type,
                    component_price_cpu, component_price_motherboard, component_price_ram,
                    component_price_gpu, component_price_cooler, component_price_cabinet,
                    component_price_psu, component_price_storage
                ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """;

            try (Connection conn = ds.getConnection();
                 BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 PreparedStatement ps = conn.prepareStatement(insertBuildSql)) {

                conn.setAutoCommit(false);
                String line = br.readLine(); // Bỏ header
                int count = 0;

                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] c = line.split(",");

                    String buildId = c[0].trim();
                    String psuBrand = c[1].trim();
                    String cabinetBrand = c[2].trim();
                    String ramBrand = c[3].trim();
                    String cabinetType = c[4].trim();
                    int cpuCores = Integer.parseInt(c[5].trim());
                    int cpuThreads = Integer.parseInt(c[6].trim());
                    int psuWattage = Integer.parseInt(c[7].trim());
                    String moboChipset = c[8].trim();
                    int storageCap = Integer.parseInt(c[9].trim());
                    int ramSpeed = Integer.parseInt(c[10].trim());
                    String gpuBrand = c[11].trim();
                    String storageType = c[12].trim();
                    String ramType = c[13].trim();
                    String coolerBrand = c[14].trim();
                    String moboModel = c[15].trim();
                    String coolerType = c[16].trim();
                    String cpuBrand = c[17].trim();
                    String moboBrand = c[18].trim();
                    int ramSize = Integer.parseInt(c[19].trim());
                    String gpuModel = c[20].trim();
                    String cpuModel = c[21].trim();

                    long pCpu = Long.parseLong(c[22].trim()) * 300L;
                    long pMobo = Long.parseLong(c[23].trim()) * 300L;
                    long pRam = Long.parseLong(c[24].trim()) * 300L;
                    long pGpu = Long.parseLong(c[25].trim()) * 300L;
                    long pCooler = Long.parseLong(c[26].trim()) * 300L;
                    long pCabinet = Long.parseLong(c[27].trim()) * 300L;
                    long pPsu = Long.parseLong(c[28].trim()) * 300L;
                    long pStorage = Long.parseLong(c[29].trim()) * 300L;
                    long assemblyFee = Long.parseLong(c[30].trim());
                    long buildPriceInr = Long.parseLong(c[31].trim());

                    long buildPriceVnd = Math.round((buildPriceInr * 300.0) / 10000.0) * 10000L;
                    String useCase = classifyUseCase(cpuCores, gpuModel, ramSize);

                    ps.setString(1, buildId);
                    ps.setString(2, useCase);
                    ps.setLong(3, buildPriceVnd);
                    ps.setLong(4, assemblyFee);
                    ps.setString(5, cpuBrand);
                    ps.setString(6, cpuModel);
                    ps.setInt(7, cpuCores);
                    ps.setInt(8, cpuThreads);
                    ps.setString(9, gpuBrand);
                    ps.setString(10, gpuModel);
                    ps.setString(11, moboBrand);
                    ps.setString(12, moboChipset);
                    ps.setString(13, moboModel);
                    ps.setString(14, ramBrand);
                    ps.setString(15, ramType);
                    ps.setInt(16, ramSize);
                    ps.setInt(17, ramSpeed);
                    ps.setString(18, storageType);
                    ps.setInt(19, storageCap);
                    ps.setString(20, psuBrand);
                    ps.setInt(21, psuWattage);
                    ps.setString(22, coolerBrand);
                    ps.setString(23, coolerType);
                    ps.setString(24, cabinetBrand);
                    ps.setString(25, cabinetType);
                    ps.setLong(26, pCpu);
                    ps.setLong(27, pMobo);
                    ps.setLong(28, pRam);
                    ps.setLong(29, pGpu);
                    ps.setLong(30, pCooler);
                    ps.setLong(31, pCabinet);
                    ps.setLong(32, pPsu);
                    ps.setLong(33, pStorage);

                    ps.addBatch();
                    if (++count % 2500 == 0) {
                        ps.executeBatch();
                    }

                    String socket = inferSocket(cpuModel, moboChipset);
                    uniqueParts.putIfAbsent("CPU|" + cpuModel,
                            new PartInfo("CPU", cpuModel, cpuBrand, pCpu, socket, null, null, 125));
                    uniqueParts.putIfAbsent("GPU|" + gpuModel,
                            new PartInfo("GPU", gpuModel, gpuBrand, pGpu, null, null, null, 220));

                    String moboName = moboBrand + " " + moboChipset + " Series";
                    uniqueParts.putIfAbsent("Mainboard|" + moboName,
                            new PartInfo("Mainboard", moboName, moboBrand, pMobo, socket, ramType, cabinetType, 50));

                    String ramName = ramBrand + " " + ramSize + "GB " + ramType + " " + ramSpeed + "MHz";
                    uniqueParts.putIfAbsent("RAM|" + ramName,
                            new PartInfo("RAM", ramName, ramBrand, pRam, null, ramType, null, 10));

                    String storageName = storageType + " " + storageCap + "GB";
                    uniqueParts.putIfAbsent("Storage|" + storageName,
                            new PartInfo("Storage", storageName, storageType, pStorage, null, null, null, 10));

                    String psuName = psuBrand + " " + psuWattage + "W";
                    uniqueParts.putIfAbsent("PSU|" + psuName,
                            new PartInfo("PSU", psuName, psuBrand, pPsu, null, null, null, psuWattage));

                    String coolerName = coolerBrand + " " + coolerType;
                    uniqueParts.putIfAbsent("Cooler|" + coolerName,
                            new PartInfo("Cooler", coolerName, coolerBrand, pCooler, null, null, null, 15));

                    String caseName = cabinetBrand + " " + cabinetType;
                    uniqueParts.putIfAbsent("Case|" + caseName,
                            new PartInfo("Case", caseName, cabinetBrand, pCabinet, null, null, cabinetType, 0));
                }
                ps.executeBatch();
                conn.commit();
                System.out.println("[Seeder] Đã nạp xong " + count + " cấu hình PC! Đang nạp linh kiện lẻ...");

                // Nạp linh kiện lẻ bằng Batch siêu tốc (chỉ mất ~2 giây)
                seedCatalogComponentsFast(conn, uniqueParts.values());
                conn.commit();
                System.out.println("[Seeder] HOÀN TẤT 100%: " + count + " cấu hình PC & " + uniqueParts.size() + " linh kiện lẻ!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void seedCatalogComponentsFast(Connection conn, Collection<PartInfo> parts) throws SQLException {
        // 1. Lấy/tạo categories
        Map<String, Integer> catIds = new HashMap<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, LOWER(name) FROM categories")) {
            while (rs.next()) {
                catIds.put(rs.getString(2), rs.getInt(1));
            }
        }
        for (String cat : List.of("CPU", "GPU", "Mainboard", "RAM", "Storage", "PSU", "Cooler", "Case")) {
            if (!catIds.containsKey(cat.toLowerCase())) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO categories (name, description, is_active) VALUES (?, ?, true) RETURNING id")) {
                    ps.setString(1, cat);
                    ps.setString(2, "Linh kiện " + cat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) catIds.put(cat.toLowerCase(), rs.getInt(1));
                    }
                }
            }
        }

        // 2. Lấy danh sách tên sản phẩm đã có trong DB (chỉ 1 query duy nhất)
        Set<String> existingNames = new HashSet<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT LOWER(name) FROM products")) {
            while (rs.next()) {
                existingNames.add(rs.getString(1));
            }
        }

        // 3. Batch INSERT vào products
        List<PartInfo> newParts = new ArrayList<>();
        try (PreparedStatement psProd = conn.prepareStatement(
                "INSERT INTO products (name, brand, specifications, description, is_active, category_id) VALUES (?, ?, ?, ?, true, ?)")) {
            for (PartInfo p : parts) {
                if (existingNames.contains(p.name.toLowerCase())) continue;
                newParts.add(p);
                psProd.setString(1, p.name);
                psProd.setString(2, p.brand);
                psProd.setString(3, p.type + " chính hãng " + p.brand);
                psProd.setString(4, "Linh kiện PC chuẩn tương thích từ hệ thống Auto Build.");
                psProd.setInt(5, catIds.get(p.type.toLowerCase()));
                psProd.addBatch();
            }
            psProd.executeBatch();
        }

        if (newParts.isEmpty()) return;

        // 4. Lấy lại map name -> id vừa tạo (1 query duy nhất)
        Map<String, Integer> prodIdMap = new HashMap<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, LOWER(name) FROM products")) {
            while (rs.next()) {
                prodIdMap.put(rs.getString(2), rs.getInt(1));
            }
        }

        // 5. Batch INSERT vào pc_components & product_variants
        try (PreparedStatement psComp = conn.prepareStatement(
                "INSERT INTO pc_components (product_id, component_type, socket, ram_type, form_factor, power_consumption_w) VALUES (?, ?, ?, ?, ?, ?)");
             PreparedStatement psVar = conn.prepareStatement(
                     "INSERT INTO product_variants (product_id, sku, price, stock_quantity, warranty_months, is_active) VALUES (?, ?, ?, 50, 36, true)")) {

            int skuIdx = 1;
            for (PartInfo p : newParts) {
                Integer pid = prodIdMap.get(p.name.toLowerCase());
                if (pid == null) continue;

                psComp.setInt(1, pid);
                psComp.setString(2, p.type);
                psComp.setString(3, p.socket);
                psComp.setString(4, p.ramType);
                psComp.setString(5, p.formFactor);
                psComp.setInt(6, p.wattage);
                psComp.addBatch();

                psVar.setInt(1, pid);
                psVar.setString(2, "SKU-" + p.type.toUpperCase() + "-" + (skuIdx++));
                psVar.setDouble(3, Math.round(p.priceVnd / 10000.0) * 10000.0);
                psVar.addBatch();
            }
            psComp.executeBatch();
            psVar.executeBatch();
        }
    }

    private String classifyUseCase(int cores, String gpu, int ramGb) {
        if (gpu.contains("4080") || gpu.contains("4090") || gpu.contains("7900") || cores >= 16) {
            return "Gaming 4K / Đồ họa 3D";
        }
        if (gpu.contains("4070") || gpu.contains("7800") || gpu.contains("7600") || gpu.contains("3060")) {
            return "Gaming Esport / Streaming";
        }
        if (cores >= 6 || ramGb >= 16) {
            return "Lập trình / Văn phòng";
        }
        return "Học tập / Cơ bản";
    }

    private String inferSocket(String cpu, String chipset) {
        String s = (cpu + " " + chipset).toUpperCase();
        if (s.contains("7950X") || s.contains("7700X") || s.contains("7600X") || s.contains("X670") || s.contains("B650")) return "AM5";
        if (s.contains("5600X") || s.contains("3000G") || s.contains("X570") || s.contains("B550") || s.contains("A520")) return "AM4";
        return "LGA1700";
    }

    private boolean hasColumn(Connection conn, String table, String column) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, table, column)) {
            return rs.next();
        }
    }

    private record PartInfo(String type, String name, String brand, long priceVnd,
                            String socket, String ramType, String formFactor, int wattage) {}
}