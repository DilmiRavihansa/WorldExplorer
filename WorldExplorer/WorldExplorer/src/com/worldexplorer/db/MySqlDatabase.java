package com.worldexplorer.db;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// External JDBC driver: MySQL Connector/J, https://dev.mysql.com/doc/connector-j/en/.
public final class MySqlDatabase {
    private static final String LOCAL_SETTINGS = "mysql.local.properties";

    public Connection open() throws SQLException {
        String password = System.getenv("WORLD_EXPLORER_DB_PASSWORD");
        if (password == null || password.isEmpty()) password = readLocalPassword();
        if (password == null || password.isEmpty()) {
            throw new IllegalStateException("Set the MySQL password in " + LOCAL_SETTINGS + " or WORLD_EXPLORER_DB_PASSWORD.");
        }
        String url = System.getenv().getOrDefault("WORLD_EXPLORER_DB_URL",
                "jdbc:mysql://localhost:3306/worldexplorer_db?sslMode=REQUIRED&connectTimeout=3000&socketTimeout=5000");
        String user = System.getenv().getOrDefault("WORLD_EXPLORER_DB_USER", "worldexplorer_app");
        try {
            DriverManager.getDriver(url);
        } catch (SQLException e) {
            throw new IllegalStateException("Load MySQL Connector/J by opening pom.xml as a Maven project.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String readLocalPassword() {
        Path workingDirectory = Path.of("").toAbsolutePath();
        Path settings = workingDirectory.resolve(LOCAL_SETTINGS);
        if (!Files.isRegularFile(settings)) {
            settings = workingDirectory.resolve("WorldExplorer/WorldExplorer").resolve(LOCAL_SETTINGS);
        }
        if (!Files.isRegularFile(settings)) {
            try {
                Path classes = Path.of(MySqlDatabase.class.getProtectionDomain().getCodeSource().getLocation().toURI());
                for (Path dir = classes; dir != null; dir = dir.getParent()) {
                    if (Files.isRegularFile(dir.resolve("pom.xml"))) {
                        settings = dir.resolve(LOCAL_SETTINGS);
                        break;
                    }
                }
            } catch (URISyntaxException e) {
                throw new IllegalStateException("Could not locate " + LOCAL_SETTINGS + ".", e);
            }
        }
        if (!Files.isRegularFile(settings)) return null;
        Properties properties = new Properties();
        try (var input = Files.newInputStream(settings)) {
            properties.load(input);
            return properties.getProperty("db.password");
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Could not read " + LOCAL_SETTINGS + ".", e);
        }
    }

    public static IllegalStateException failure(String operation, SQLException cause) {
        System.getLogger(MySqlDatabase.class.getName()).log(System.Logger.Level.WARNING,
                operation + " failed (SQL state " + cause.getSQLState() + ", code " + cause.getErrorCode() + ").");
        String message = switch (cause.getErrorCode()) {
            case 1044, 1045 -> "MySQL rejected the app login. Check the database username and password.";
            case 1049, 1146 -> "The database or table is missing. Run schema.sql in MySQL Workbench.";
            case 1142 -> "The MySQL app account is missing grants. Check schema.sql.";
            default -> cause.getSQLState() != null && cause.getSQLState().startsWith("08")
                    ? "Could not connect to MySQL. Check that the server is running and TLS is enabled."
                    : operation + " failed. Check the MySQL connection and setup.";
        };
        return new IllegalStateException(message, cause);
    }
}
