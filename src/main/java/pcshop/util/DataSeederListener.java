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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@WebListener
public class DataSeederListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            // Kích hoạt Hibernate để tự tạo bảng pc_builds nếu chưa tồn tại
            DBUtil.getEntityManager().close();

            DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/pcshop");
            try (Connection conn = ds.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM pc_builds")) {

                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("[Seeder] Bảng pc_builds đã có dữ liệu, bỏ qua import.");
                    return;
                }
            }

            InputStream is = getClass().getClassLoader().getResourceAsStream("Data/Pc_build_data_clean.csv");
            if (is == null) {
                System.err.println("[Seeder] Không tìm thấy file data/Pc_build_data_clean.csv");
                return;
            }

            String sql = """
                INSERT INTO pc_builds (
                    build_id, psu_brand, cabinet_brand, ram_brand, cabinet_type,
                    cpu_cores, cpu_threads, psu_wattage, motherboard_chipset, storage_capacity_gb,
                    ram_speed_mhz, gpu_brand, storage_type, ram_type, cooler_brand,
                    motherboard_model, cooler_type, cpu_brand, motherboard_brand, ram_size_gb,
                    gpu_model, cpu_model, component_price_cpu, component_price_motherboard,
                    component_price_ram, component_price_gpu, component_price_cooler,
                    component_price_cabinet, component_price_psu, component_price_storage,
                    assembly_fee, build_price_inr
                ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """;

            try (Connection conn = ds.getConnection();
                 BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                conn.setAutoCommit(false);
                String line = br.readLine(); // Bỏ qua dòng tiêu đề (header)
                int count = 0;

                while ((line = br.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] c = line.split(",");

                    ps.setString(1, c[0].trim());
                    ps.setString(2, c[1].trim());
                    ps.setString(3, c[2].trim());
                    ps.setString(4, c[3].trim());
                    ps.setString(5, c[4].trim());
                    ps.setInt(6, Integer.parseInt(c[5].trim()));
                    ps.setInt(7, Integer.parseInt(c[6].trim()));
                    ps.setInt(8, Integer.parseInt(c[7].trim()));
                    ps.setString(9, c[8].trim());
                    ps.setInt(10, Integer.parseInt(c[9].trim()));
                    ps.setInt(11, Integer.parseInt(c[10].trim()));
                    ps.setString(12, c[11].trim());
                    ps.setString(13, c[12].trim());
                    ps.setString(14, c[13].trim());
                    ps.setString(15, c[14].trim());
                    ps.setString(16, c[15].trim());
                    ps.setString(17, c[16].trim());
                    ps.setString(18, c[17].trim());
                    ps.setString(19, c[18].trim());
                    ps.setInt(20, Integer.parseInt(c[19].trim()));
                    ps.setString(21, c[20].trim());
                    ps.setString(22, c[21].trim());
                    ps.setInt(23, Integer.parseInt(c[22].trim()));
                    ps.setInt(24, Integer.parseInt(c[23].trim()));
                    ps.setInt(25, Integer.parseInt(c[24].trim()));
                    ps.setInt(26, Integer.parseInt(c[25].trim()));
                    ps.setInt(27, Integer.parseInt(c[26].trim()));
                    ps.setInt(28, Integer.parseInt(c[27].trim()));
                    ps.setInt(29, Integer.parseInt(c[28].trim()));
                    ps.setInt(30, Integer.parseInt(c[29].trim()));
                    ps.setInt(31, Integer.parseInt(c[30].trim()));
                    ps.setInt(32, Integer.parseInt(c[31].trim()));

                    ps.addBatch();
                    if (++count % 1000 == 0) {
                        ps.executeBatch();
                    }
                }
                ps.executeBatch();
                conn.commit();
                System.out.println("[Seeder] Đã import thành công " + count + " dòng vào Render!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}