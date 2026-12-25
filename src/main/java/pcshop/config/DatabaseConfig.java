package pcshop.config;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

public class DatabaseConfig {


    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:postgresql://dpg-dcclnps0916s7386n01g-a.oregon-postgres.render.com:5432/database_tdfi?sslmode=require");
        config.setUsername("database_tdfi_user");
        config.setPassword("j7H1Wj6w0iLcQJxAsqJGee5jSMQcvzNw");

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);

        dataSource = new HikariDataSource(config);
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static void close() {
        dataSource.close();
    }
}