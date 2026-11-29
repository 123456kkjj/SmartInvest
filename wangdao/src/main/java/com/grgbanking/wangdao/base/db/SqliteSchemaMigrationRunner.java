package com.grgbanking.wangdao.base.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQLite schema migration runner.
 *
 * <p>SQLite stores a schema version in the database header via {@code PRAGMA user_version},
 * so no extra migration-history table is required. Migration scripts under
 * {@code classpath:db/sqlite/V*__*.sql} are immutable once released and are applied in
 * ascending numeric version order.</p>
 *
 * <p>Existing databases created before this runner was introduced have user_version=0.
 * A non-empty database is treated as the legacy baseline (version 1), then only newer
 * migrations are applied. A database with no user tables is a fatal configuration error:
 * the installer must copy the seed database first.</p>
 */
@Component
public class SqliteSchemaMigrationRunner {

    private static final Logger log = LoggerFactory.getLogger(SqliteSchemaMigrationRunner.class);
    private static final String MIGRATION_LOCATION = "classpath*:db/sqlite/V*__*.sql";
    private static final int LEGACY_BASELINE_VERSION = 1;
    private static final Pattern VERSION_PATTERN = Pattern.compile("^V(\\d+)__.*\\.sql$");

    private final DataSource dataSource;

    public SqliteSchemaMigrationRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Run while Spring is creating singletons, before the embedded web server accepts requests.
    // Migration failure aborts application startup instead of serving against a half-upgraded schema.
    @PostConstruct
    public void migrateOnStartup() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            if (!"SQLite".equalsIgnoreCase(metaData.getDatabaseProductName())) {
                return;
            }
            migrate(connection);
        } catch (Exception e) {
            throw new IllegalStateException("SQLite schema migration failed", e);
        }
    }

    private void migrate(Connection connection) throws Exception {
        List<Migration> migrations = loadMigrations();
        int currentVersion = readVersion(connection);

        if (currentVersion == 0) {
            if (countUserTables(connection) == 0) {
                throw new IllegalStateException(
                        "SQLite database is empty and no seed database was initialized; " +
                                "the installer must copy db/app.db before starting the application");
            }
            // v1 is the existing 54-table baseline shipped before PRAGMA user_version existed.
            currentVersion = LEGACY_BASELINE_VERSION;
            writeVersion(connection, currentVersion);
            log.info("[sqlite-migrate] legacy database detected, baseline version set to {}", currentVersion);
        }

        List<Migration> pending = new ArrayList<>();
        for (Migration migration : migrations) {
            if (migration.version > currentVersion) {
                pending.add(migration);
            }
        }
        if (pending.isEmpty()) {
            log.info("[sqlite-migrate] database schema is up to date: version={}", currentVersion);
            return;
        }

        backupDatabase(connection);
        Collections.sort(pending, Comparator.comparingInt(m -> m.version));

        for (Migration migration : pending) {
            applyMigration(connection, migration);
        }
        log.info("[sqlite-migrate] schema upgraded from version {} to {}", currentVersion,
                pending.get(pending.size() - 1).version);
    }

    private List<Migration> loadMigrations() throws Exception {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources(MIGRATION_LOCATION);
        List<Migration> migrations = new ArrayList<>();
        for (Resource resource : resources) {
            if (!resource.isReadable()) {
                continue;
            }
            String filename = resource.getFilename();
            if (filename == null) {
                continue;
            }
            Matcher matcher = VERSION_PATTERN.matcher(filename);
            if (!matcher.matches()) {
                continue;
            }
            migrations.add(new Migration(Integer.parseInt(matcher.group(1)), resource));
        }
        Collections.sort(migrations, Comparator.comparingInt(m -> m.version));
        return migrations;
    }

    private void applyMigration(Connection connection, Migration migration) throws Exception {
        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            log.info("[sqlite-migrate] applying V{} ({})", migration.version, migration.resource.getFilename());
            ScriptUtils.executeSqlScript(connection, migration.resource);
            writeVersion(connection, migration.version);
            connection.commit();
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (Exception rollbackError) {
                log.error("[sqlite-migrate] rollback failed", rollbackError);
            }
            throw new IllegalStateException("Failed to apply SQLite migration V" + migration.version, e);
        } finally {
            try {
                connection.setAutoCommit(oldAutoCommit);
            } catch (Exception ignored) {
                // Connection is about to be closed by Hikari; do not mask migration result.
            }
        }
    }

    private int readVersion(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void writeVersion(Connection connection, int version) throws Exception {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA user_version = " + version);
        }
    }

    private long countUserTables(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    private void backupDatabase(Connection connection) throws Exception {
        String url = connection.getMetaData().getURL();
        if (url == null || !url.startsWith("jdbc:sqlite:")) {
            return;
        }
        String path = url.substring("jdbc:sqlite:".length());
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }
        if (path.isEmpty() || ":memory:".equals(path)) {
            return;
        }
        File dbFile = new File(path);
        if (!dbFile.isFile()) {
            return;
        }
        String suffix = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        File backupFile = new File(dbFile.getParentFile(), dbFile.getName() + ".bak-" + suffix);
        String escaped = backupFile.getAbsolutePath().replace("'", "''");
        try (Statement statement = connection.createStatement()) {
            // VACUUM INTO creates a transactionally consistent copy, including WAL content.
            statement.execute("VACUUM INTO '" + escaped + "'");
        }
        log.info("[sqlite-migrate] backup created: {}", backupFile.getAbsolutePath());
    }

    private static final class Migration {
        private final int version;
        private final Resource resource;

        private Migration(int version, Resource resource) {
            this.version = version;
            this.resource = resource;
        }
    }
}
