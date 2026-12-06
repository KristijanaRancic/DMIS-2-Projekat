package rs.projekat379.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import javax.sql.DataSource;

public class Baza {

    private static final HikariDataSource IZVOR;

    static {
        Properties p = new Properties();
        try (InputStream in = Baza.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Fali db.properties u src/main/resources");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Ne mogu da ucitam db.properties", e);
        }
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(p.getProperty("url"));
        cfg.setUsername(p.getProperty("user"));
        cfg.setPassword(p.getProperty("password"));
        cfg.setMaximumPoolSize(10);
        IZVOR = new HikariDataSource(cfg);
    }

    public static DataSource izvor() {
        return IZVOR;
    }
}