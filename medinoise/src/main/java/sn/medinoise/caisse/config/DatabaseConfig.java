package sn.medinoise.caisse.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuration et pool de connexions PostgreSQL (HikariCP)
 * La Médinoise — Application Multi-Caisse
 */
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);
    private static HikariDataSource dataSource;
    private static final String CONFIG_FILE = "/db.properties";

    static {
        initialiserPool();
    }

    private static void initialiserPool() {
        try {
            Properties props = chargerProperties();
            HikariConfig config = new HikariConfig();

            config.setJdbcUrl(props.getProperty("db.url",
                "jdbc:postgresql://localhost:5432/medinoise_db"));
            config.setUsername(props.getProperty("db.username", "postgres"));
            config.setPassword(props.getProperty("db.password", "postgres"));
            config.setDriverClassName("org.postgresql.Driver");

            // Pool settings
            config.setMinimumIdle(2);
            config.setMaximumPoolSize(10);
            config.setConnectionTimeout(30_000);
            config.setIdleTimeout(600_000);
            config.setMaxLifetime(1_800_000);
            config.setPoolName("MedinoiseCaissePool");

            // Performance
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            dataSource = new HikariDataSource(config);
            log.info("Pool HikariCP initialisé — La Médinoise DB");
        } catch (Exception e) {
            log.error("Erreur initialisation pool DB: {}", e.getMessage(), e);
            throw new RuntimeException("Impossible de se connecter à la base de données", e);
        }
    }

    private static Properties chargerProperties() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            log.warn("Fichier {} non trouvé, utilisation des paramètres par défaut", CONFIG_FILE);
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void fermer() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("Pool de connexions fermé");
        }
    }

    /** Test de connexion */
    public static boolean testerConnexion() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            log.error("Test connexion échoué: {}", e.getMessage());
            return false;
        }
    }
}
