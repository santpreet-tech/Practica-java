package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Loads MySQL settings from db.properties or environment variables and opens JDBC connections.
 */
public final class DBConnection {
    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    private DBConnection() {
    }

    /**
     * Opens a new JDBC connection using db.properties with fallback to environment variables.
     */
    public static Connection getConnection() throws SQLException {
        loadDriver();
        Properties props = loadConfig();

        String url = resolveValue(props, "url", "DB_URL");
        String user = resolveValue(props, "user", "DB_USER");
        String password = resolvePassword(props, "password", "DB_PASSWORD");

        if (isBlank(url) || isBlank(user) || password == null) {
            throw new SQLException(
                    "Missing database configuration. Set url, user, password in db.properties "
                    + "or DB_URL, DB_USER, DB_PASSWORD environment variables.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Verifies database connectivity on application startup.
     */
    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn == null || !conn.isValid(3)) {
                throw new SQLException("Database connection validation failed.");
            }
        }
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "MySQL Connector/J driver not found. Place mysql-connector-j-*.jar inside lib/.", ex);
        }
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        File file = new File(PROPERTIES_FILE);
        if (file.isFile()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException ignored) {
                // Fall back to environment variables if db.properties cannot be read.
            }
        }
        return props;
    }

    private static String resolveValue(Properties props, String propKey, String envKey) {
        String val = props.getProperty(propKey);
        if (!isBlank(val)) {
            return val.trim();
        }
        String env = System.getenv(envKey);
        return env == null ? null : env.trim();
    }

    private static String resolvePassword(Properties props, String propKey, String envKey) {
        if (props.containsKey(propKey)) {
            String val = props.getProperty(propKey);
            if (val != null && !val.isEmpty()) {
                return val;
            }
        }
        String env = System.getenv(envKey);
        if (env != null) {
            return env;
        }
        return props.containsKey(propKey) ? props.getProperty(propKey) : null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
