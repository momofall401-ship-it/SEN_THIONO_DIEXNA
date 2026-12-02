package sn.senthioonodiexna.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 3306;
    private static final String DB_NAME = "sen_thioono_diexna";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    private static HikariDataSource dataSource;

    private DatabaseConfig() {}

    public static synchronized void initialize() {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }

        String host = System.getProperty("db.host", DEFAULT_HOST);
        int port = Integer.getInteger("db.port", DEFAULT_PORT);
        String user = System.getProperty("db.user", DEFAULT_USER);
        String password = System.getProperty("db.password", DEFAULT_PASS);

        // 1. Assurer la création de la base de données si elle n'existe pas
        ensureDatabaseExists(host, port, user, password);

        // 2. Initialiser le pool de connexion HikariCP
        String jdbcUrl = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8",
                host, port, DB_NAME);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(10000);
        config.setPoolName("SenThioonoPool");

        try {
            dataSource = new HikariDataSource(config);
            logger.info("Pool de connexions HikariCP initialisé avec succès pour {}", jdbcUrl);
        } catch (Exception e) {
            logger.error("Erreur lors de la création du pool HikariCP avec le mot de passe par défaut. Tentative avec 'root'...", e);
            // Essai de repli avec password 'root'
            config.setPassword("root");
            dataSource = new HikariDataSource(config);
        }

        // 3. Exécuter le schéma et le seed si la table utilisateur n'existe pas encore
        ensureTablesAndSeedData();
    }

    private static void ensureDatabaseExists(String host, int port, String user, String password) {
        String serverUrl = String.format("jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", host, port);
        try (Connection conn = tryConnectServer(serverUrl, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;");
            logger.info("Base de données {} vérifiée/créée avec succès.", DB_NAME);
        } catch (SQLException e) {
            logger.warn("Attention lors de la création de la base : {}", e.getMessage());
        }
    }

    private static Connection tryConnectServer(String url, String user, String password) throws SQLException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            if ("".equals(password)) {
                return DriverManager.getConnection(url, user, "root");
            }
            throw e;
        }
    }

    private static void ensureTablesAndSeedData() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            boolean tablesExist = false;
            try (ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'utilisateur'")) {
                if (rs.next()) {
                    tablesExist = true;
                }
            }

            if (!tablesExist) {
                logger.info("Initialisation du schéma et des données de base de Sen Thioono Diexna...");
                executeSqlResource(conn, "/db/schema.sql");
                executeSqlResource(conn, "/db/seed_data.sql");
                logger.info("Schéma et données initiales insérés avec succès !");
            } else {
                ensureCategorieColumn(conn, "demarche", "Identité et documents personnels", "titre");
                ensureCategorieColumn(conn, "faq", "Général", "id");
                ensureSecurityTables(conn);
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la vérification/initialisation des tables : ", e);
        }
    }

    private static void ensureSecurityTables(Connection conn) {
        String createSession = "CREATE TABLE IF NOT EXISTS `session_active` (" +
                "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                "`token_session` VARCHAR(64) NOT NULL UNIQUE," +
                "`id_utilisateur` INT NOT NULL," +
                "`profil_connexion` VARCHAR(30) NOT NULL," +
                "`machine_info` VARCHAR(150) NULL," +
                "`date_connexion` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "`derniere_activite` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "`expire_le` TIMESTAMP NOT NULL," +
                "`est_active` TINYINT(1) NOT NULL DEFAULT 1," +
                "CONSTRAINT `fk_session_user` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id`) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        String createJournal = "CREATE TABLE IF NOT EXISTS `journal_connexion` (" +
                "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                "`id_utilisateur` INT NULL," +
                "`email_tente` VARCHAR(150) NOT NULL," +
                "`profil_tente` VARCHAR(30) NULL," +
                "`action` ENUM('CONNEXION_REUSSIE', 'CONNEXION_REFUSEE', 'DECONNEXION', 'SESSION_EXPIREE') NOT NULL," +
                "`details` VARCHAR(255) NULL," +
                "`machine_info` VARCHAR(150) NULL," +
                "`date_evenement` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "CONSTRAINT `fk_journal_user` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id`) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        String createHabilitation = "CREATE TABLE IF NOT EXISTS `habilitation_agent` (" +
                "`id` INT AUTO_INCREMENT PRIMARY KEY," +
                "`numero_identification` VARCHAR(50) NOT NULL UNIQUE," +
                "`role_attribue` ENUM('AGENT', 'RESPONSABLE', 'ADMIN') NOT NULL," +
                "`id_service` INT NULL," +
                "`est_utilise` TINYINT(1) NOT NULL DEFAULT 0," +
                "`id_utilisateur` INT NULL," +
                "`date_creation` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "CONSTRAINT `fk_hab_service` FOREIGN KEY (`id_service`) REFERENCES `service_administratif` (`id`) ON DELETE SET NULL," +
                "CONSTRAINT `fk_hab_user` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id`) ON DELETE SET NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createSession);
            stmt.executeUpdate(createJournal);
            stmt.executeUpdate(createHabilitation);
            try (ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM `utilisateur` LIKE 'numero_identification'")) {
                if (!rs.next()) {
                    stmt.executeUpdate("ALTER TABLE `utilisateur` ADD COLUMN `numero_identification` VARCHAR(50) NULL UNIQUE AFTER `id_service`");
                    logger.info("Colonne 'numero_identification' ajoutée automatiquement à utilisateur.");
                }
            }
            ensureDefaultHabilitations(stmt);
        } catch (SQLException e) {
            logger.warn("Vérification des tables de sécurité ignorée : {}", e.getMessage());
        }
    }

    private static void ensureDefaultHabilitations(Statement stmt) throws SQLException {
        stmt.executeUpdate("UPDATE `utilisateur` SET `numero_identification` = 'ADM-2026-001' WHERE `email` = 'admin@senthioono.sn' AND (`numero_identification` IS NULL OR `numero_identification` = '')");
        stmt.executeUpdate("UPDATE `utilisateur` SET `numero_identification` = 'RES-2026-001' WHERE `email` = 'responsable.dpaf@senthioono.sn' AND (`numero_identification` IS NULL OR `numero_identification` = '')");
        stmt.executeUpdate("UPDATE `utilisateur` SET `numero_identification` = 'DPAF-2026-001' WHERE `email` = 'agent.dpaf@senthioono.sn' AND (`numero_identification` IS NULL OR `numero_identification` = '')");
        stmt.executeUpdate("UPDATE `utilisateur` SET `numero_identification` = 'JUS-2026-001' WHERE `email` = 'agent.justice@senthioono.sn' AND (`numero_identification` IS NULL OR `numero_identification` = '')");
        stmt.executeUpdate("UPDATE `utilisateur` SET `numero_identification` = 'DAF-2026-001' WHERE `email` = 'agent.daf@senthioono.sn' AND (`numero_identification` IS NULL OR `numero_identification` = '')");

        stmt.executeUpdate("INSERT IGNORE INTO `habilitation_agent` (`numero_identification`, `role_attribue`, `id_service`, `est_utilise`) VALUES " +
                "('ADM-2026-001', 'ADMIN', NULL, 1)," +
                "('RES-2026-001', 'RESPONSABLE', 2, 1)," +
                "('DPAF-2026-001', 'AGENT', 2, 1)," +
                "('JUS-2026-001', 'AGENT', 1, 1)," +
                "('DAF-2026-001', 'AGENT', 3, 1)," +
                "('DAF-2026-002', 'AGENT', 3, 0)," +
                "('DAF-2026-003', 'AGENT', 3, 0)," +
                "('RES-2026-002', 'RESPONSABLE', 2, 0)," +
                "('ADM-2026-002', 'ADMIN', NULL, 0)");
    }

    private static void ensureCategorieColumn(Connection conn, String tableName, String defaultValue, String afterColumn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM `" + tableName + "` LIKE 'categorie'")) {
            if (!rs.next()) {
                stmt.executeUpdate("ALTER TABLE `" + tableName + "` ADD COLUMN `categorie` VARCHAR(100) NOT NULL DEFAULT '"
                        + defaultValue.replace("'", "''") + "' AFTER `" + afterColumn + "`");
                logger.info("Colonne 'categorie' ajoutée automatiquement à la table {}.", tableName);
            }
        } catch (SQLException e) {
            logger.warn("Vérification colonne categorie sur {} ignorée : {}", tableName, e.getMessage());
        }
    }

    public static void executeSqlResource(Connection conn, String resourcePath) {
        try (InputStream is = DatabaseConfig.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                logger.warn("Ressource SQL introuvable : {}", resourcePath);
                return;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("--") || line.startsWith("/*") || line.isEmpty()) {
                        continue;
                    }
                    sb.append(line).append(" ");
                    if (line.endsWith(";")) {
                        String sql = sb.toString().trim();
                        if (!sql.isEmpty() && !sql.startsWith("USE") && !sql.startsWith("CREATE DATABASE")) {
                            stmt.execute(sql);
                        }
                        sb = new StringBuilder();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors de l'exécution du script SQL {} : {}", resourcePath, e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            initialize();
        }
        return dataSource.getConnection();
    }

    public static synchronized void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Pool de connexions fermé.");
        }
    }
}
