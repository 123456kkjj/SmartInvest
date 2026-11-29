package com.grgbanking.wangdao.base.db;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression test for the no-extra-table SQLite migration mechanism.
 */
class SqliteSchemaMigrationRunnerTest {

    @Test
    void migratesLegacyDatabaseAndRestoresEnabledGuardSemantics() throws Exception {
        Path db = Files.createTempFile("sqlite-schema-migration-", ".db");
        String url = "jdbc:sqlite:" + db.toString().replace('\\', '/');

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE llm_model_config (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "base_url TEXT NOT NULL," +
                    "api_key TEXT NOT NULL," +
                    "model TEXT NOT NULL," +
                    "temperature NUMERIC," +
                    "max_tokens INTEGER," +
                    "extra TEXT," +
                    "enabled INTEGER NOT NULL DEFAULT 0," +
                    "create_id INTEGER," +
                    "create_time TEXT," +
                    "update_id INTEGER," +
                    "update_time TEXT" +
                    ")");
            // Simulate a database created before PRAGMA user_version was introduced.
            statement.execute("PRAGMA user_version = 0");
        }

        SqliteSchemaMigrationRunner runner =
                new SqliteSchemaMigrationRunner(new DriverManagerDataSource(url));
        runner.migrateOnStartup();

        try (Connection connection = DriverManager.getConnection(url)) {
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery("PRAGMA user_version")) {
                assertTrue(rs.next());
                assertEquals(3, rs.getInt(1));
            }

            boolean generatedColumnFound = false;
            List<String> columnOrder = new ArrayList<>();
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery("PRAGMA table_xinfo(llm_model_config)")) {
                while (rs.next()) {
                    columnOrder.add(rs.getString("name"));
                    if ("enabled_guard".equalsIgnoreCase(rs.getString("name"))) {
                        generatedColumnFound = true;
                        assertEquals(2, rs.getInt("hidden"));
                    }
                }
            }
            assertTrue(generatedColumnFound, "enabled_guard generated column should exist");
            assertEquals("enabled", columnOrder.get(columnOrder.indexOf("enabled_guard") - 1),
                    "enabled_guard must follow enabled, matching MySQL column order");

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO llm_model_config" +
                        "(name,base_url,api_key,model,enabled) VALUES" +
                        "('disabled-1','u','k','m',0)");
                statement.executeUpdate("INSERT INTO llm_model_config" +
                        "(name,base_url,api_key,model,enabled) VALUES" +
                        "('disabled-2','u','k','m',0)");
                statement.executeUpdate("INSERT INTO llm_model_config" +
                        "(name,base_url,api_key,model,enabled) VALUES" +
                        "('enabled-1','u','k','m',1)");
                assertThrows(SQLException.class, () -> statement.executeUpdate(
                        "INSERT INTO llm_model_config" +
                                "(name,base_url,api_key,model,enabled) VALUES" +
                                "('enabled-2','u','k','m',1)"));
            }

            Path backup;
            try (Stream<Path> files = Files.list(db.getParent())) {
                backup = files.filter(path -> path.getFileName().toString()
                                .startsWith(db.getFileName() + ".bak-"))
                        .findFirst().orElse(null);
            }
            assertTrue(backup != null, "migration must create a backup");
            Files.deleteIfExists(backup);
        } finally {
            Files.deleteIfExists(db);
        }
    }
}
