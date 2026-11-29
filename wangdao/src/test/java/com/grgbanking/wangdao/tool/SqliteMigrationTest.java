package com.grgbanking.wangdao.tool;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 一次性迁移工具：MySQL → SQLite。
 * 通过 JDBC 元数据建表/建索引，再逐表复制数据，并逐表校验行数。
 * 运行方式：
 * mvn -q -Dtest=SqliteMigrationTest -Dmysql.url=... -Dmysql.user=root -Dmysql.password=... -Dsqlite.path=target/app.db test
 */
public class SqliteMigrationTest {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TM = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String mysqlDb = System.getProperty("mysql.db",
            System.getenv().getOrDefault("MYSQL_DB", "aimodel_doc"));
    private final String mysqlUrl = System.getProperty("mysql.url",
            "jdbc:mysql://127.0.0.1:3307/" + mysqlDb
                    + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
    private final String mysqlUser = System.getProperty("mysql.user", "root");
    private final String mysqlPass = System.getProperty("mysql.password", "Xinge@2026");
    private final String sqlitePath = System.getProperty("sqlite.path",
            System.getenv().getOrDefault("SQLITE_PATH", "target/app.db"));

    @Test
    void migrate() throws Exception {
        Path dbPath = Paths.get(sqlitePath).toAbsolutePath();
        Files.createDirectories(dbPath.getParent());
        Files.deleteIfExists(dbPath);
        try (Connection mysql = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPass);
             Connection sqlite = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toString().replace('\\', '/'))) {

            try (Statement st = sqlite.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute("PRAGMA busy_timeout=5000");
                st.execute("PRAGMA synchronous=NORMAL");
            }

            String catalog = mysql.getCatalog();
            List<String> tables = listTables(mysql);
            System.out.println("[migrate] tables=" + tables.size() + " -> " + dbPath);

            for (String table : tables) {
                List<ColumnInfo> columns = readColumns(mysql, catalog, table);
                List<String> pk = readPrimaryKey(mysql, catalog, table);
                createTable(sqlite, table, columns, pk);
                createIndexes(mysql, sqlite, catalog, table, columns);
                copyData(mysql, sqlite, table, columns);
            }
            verify(mysql, sqlite, tables);
            // 种子库发布前 checkpoint 成单文件，避免只复制 app.db 丢失 WAL 中的数据
            try (Statement st = sqlite.createStatement()) {
                st.execute("PRAGMA wal_checkpoint(TRUNCATE)");
                st.execute("PRAGMA journal_mode=DELETE");
            }
            System.out.println("[migrate] DONE: " + dbPath);
        }
    }

    private List<String> listTables(Connection mysql) throws SQLException {
        List<String> tables = new ArrayList<>();
        try (Statement st = mysql.createStatement();
             ResultSet rs = st.executeQuery("SHOW FULL TABLES WHERE Table_type='BASE TABLE'")) {
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        }
        Collections.sort(tables);
        return tables;
    }

    private List<ColumnInfo> readColumns(Connection mysql, String catalog, String table) throws SQLException {
        // MySQL 8 的 DEFAULT_GENERATED（DEFAULT CURRENT_TIMESTAMP）也会让 JDBC 报 IS_GENERATEDCOLUMN=YES，
        // 必须用 EXTRA 精确区分真正的生成列。
        Map<String, String> extras = new HashMap<>();
        try (PreparedStatement ps = mysql.prepareStatement(
                "SELECT COLUMN_NAME, EXTRA FROM information_schema.columns WHERE table_schema=? AND table_name=?")) {
            ps.setString(1, catalog);
            ps.setString(2, table);
            try (ResultSet er = ps.executeQuery()) {
                while (er.next()) {
                    extras.put(er.getString(1), er.getString(2));
                }
            }
        }
        List<ColumnInfo> columns = new ArrayList<>();
        try (ResultSet rs = mysql.getMetaData().getColumns(catalog, null, table, "%")) {
            while (rs.next()) {
                ColumnInfo c = new ColumnInfo();
                c.name = rs.getString("COLUMN_NAME");
                c.typeName = rs.getString("TYPE_NAME");
                c.dataType = rs.getInt("DATA_TYPE");
                c.size = rs.getInt("COLUMN_SIZE");
                c.nullable = rs.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls;
                c.defaultValue = rs.getString("COLUMN_DEF");
                String auto = null;
                try {
                    auto = rs.getString("IS_AUTOINCREMENT");
                } catch (Exception ignore) {
                }
                c.autoIncrement = "YES".equalsIgnoreCase(auto);
                String extra = extras.get(c.name);
                if (extra != null) {
                    String upper = extra.toUpperCase();
                    // 只跳过真正的生成列；DEFAULT_GENERATED 是默认值标记，不是生成列
                    c.generated = upper.contains("VIRTUAL GENERATED") || upper.contains("STORED GENERATED");
                } else {
                    String generated = null;
                    try {
                        generated = rs.getString("IS_GENERATEDCOLUMN");
                    } catch (Exception ignore) {
                    }
                    c.generated = "YES".equalsIgnoreCase(generated);
                }
                columns.add(c);
            }
        }
        return columns;
    }

    private List<String> readPrimaryKey(Connection mysql, String catalog, String table) throws SQLException {
        Map<Integer, String> ordered = new TreeMap<>();
        try (ResultSet rs = mysql.getMetaData().getPrimaryKeys(catalog, null, table)) {
            while (rs.next()) {
                ordered.put(rs.getInt("KEY_SEQ"), rs.getString("COLUMN_NAME"));
            }
        }
        return new ArrayList<>(ordered.values());
    }

    private void createTable(Connection sqlite, String table, List<ColumnInfo> columns, List<String> pk) throws SQLException {
        boolean inlinePk = pk.size() == 1
                && columns.stream().anyMatch(c -> c.name.equals(pk.get(0)) && c.autoIncrement && !c.generated);
        List<String> defs = new ArrayList<>();
        for (ColumnInfo c : columns) {
            if (c.generated) {
                // 与 MySQL 生成列保持一致。目前业务表只有这一张包含生成列；
                // 如果以后新增生成列，应在这里补显式表达式，不能静默丢弃。
                if ("llm_model_config".equals(table) && "enabled_guard".equals(c.name)) {
                    defs.add(q(c.name) + " INTEGER GENERATED ALWAYS AS " +
                            "(CASE WHEN \"enabled\" = 1 THEN 1 ELSE NULL END) VIRTUAL");
                }
                continue;
            }
            if (inlinePk && c.name.equals(pk.get(0))) {
                defs.add(q(c.name) + " INTEGER PRIMARY KEY AUTOINCREMENT");
                continue;
            }
            StringBuilder d = new StringBuilder(q(c.name)).append(' ').append(sqliteType(c));
            if (!c.nullable) {
                d.append(" NOT NULL");
            }
            String def = sqliteDefault(c);
            if (def != null) {
                d.append(" DEFAULT ").append(def);
            }
            defs.add(d.toString());
        }
        if (!inlinePk && !pk.isEmpty()) {
            defs.add("PRIMARY KEY (" + pk.stream().map(this::q).collect(Collectors.joining(", ")) + ")");
        }
        String sql = "CREATE TABLE " + q(table) + " (\n  " + String.join(",\n  ", defs) + "\n)";
        try (Statement st = sqlite.createStatement()) {
            st.execute(sql);
        }
    }

    private void createIndexes(Connection mysql, Connection sqlite, String catalog, String table,
                               List<ColumnInfo> columns) throws SQLException {
        Map<String, IndexInfo> indexes = new LinkedHashMap<>();
        try (ResultSet rs = mysql.getMetaData().getIndexInfo(catalog, null, table, false, false)) {
            while (rs.next()) {
                short type = rs.getShort("TYPE");
                if (type == DatabaseMetaData.tableIndexStatistic) {
                    continue;
                }
                String name = rs.getString("INDEX_NAME");
                if (name == null || "PRIMARY".equalsIgnoreCase(name)) {
                    continue;
                }
                boolean nonUnique = rs.getBoolean("NON_UNIQUE");
                String column = rs.getString("COLUMN_NAME");
                if (column == null) {
                    continue;
                }
                indexes.computeIfAbsent(name, k -> new IndexInfo(nonUnique)).columns.add(column);
            }
        }
        for (Map.Entry<String, IndexInfo> e : indexes.entrySet()) {
            IndexInfo info = e.getValue();
            String idxName = (table + "_" + e.getKey()).replaceAll("[^A-Za-z0-9_]", "_");
            String sql = "CREATE " + (info.nonUnique ? "" : "UNIQUE ") + "INDEX " + q(idxName)
                    + " ON " + q(table) + " (" + info.columns.stream().map(this::q).collect(Collectors.joining(", ")) + ")";
            try (Statement st = sqlite.createStatement()) {
                st.execute(sql);
            }
        }
    }

    private void copyData(Connection mysql, Connection sqlite, String table, List<ColumnInfo> columns) throws SQLException {
        List<ColumnInfo> dataColumns = columns.stream().filter(c -> !c.generated).collect(Collectors.toList());
        String select = "SELECT " + dataColumns.stream().map(c -> mq(c.name)).collect(Collectors.joining(", "))
                + " FROM " + mq(table);
        String insert = "INSERT INTO " + q(table) + " (" + dataColumns.stream().map(c -> q(c.name)).collect(Collectors.joining(", "))
                + ") VALUES (" + dataColumns.stream().map(c -> "?").collect(Collectors.joining(", ")) + ")";
        long rows = 0;
        try (Statement st = mysql.createStatement();
             ResultSet rs = st.executeQuery(select)) {
            sqlite.setAutoCommit(false);
            PreparedStatement ps = sqlite.prepareStatement(insert);
            try {
                while (rs.next()) {
                    for (int i = 0; i < dataColumns.size(); i++) {
                        bind(ps, i + 1, dataColumns.get(i), rs.getObject(i + 1));
                    }
                    ps.addBatch();
                    rows++;
                    if (rows % 500 == 0) {
                        ps.executeBatch();
                    }
                }
                ps.executeBatch();
            } finally {
                // 必须在 commit 前关闭语句，否则 SQLite 报 "SQL statements in progress"
                ps.close();
            }
            sqlite.commit();
            sqlite.setAutoCommit(true);
        }
        System.out.println("[migrate] " + table + " rows=" + rows);
    }

    private void bind(PreparedStatement ps, int index, ColumnInfo c, Object value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.NULL);
            return;
        }
        if (value instanceof Boolean) {
            ps.setInt(index, ((Boolean) value) ? 1 : 0);
            return;
        }
        if (value instanceof byte[]) {
            byte[] b = (byte[]) value;
            if (c.typeName != null && c.typeName.toLowerCase().startsWith("bit")) {
                ps.setInt(index, b.length > 0 ? (b[0] & 0xFF) : 0);
            } else {
                ps.setBytes(index, b);
            }
            return;
        }
        if (value instanceof LocalDateTime) {
            ps.setString(index, ((LocalDateTime) value).format(DT));
            return;
        }
        if (value instanceof Timestamp) {
            ps.setString(index, ((Timestamp) value).toLocalDateTime().format(DT));
            return;
        }
        if (value instanceof LocalDate || value instanceof java.sql.Date) {
            ps.setString(index, value.toString());
            return;
        }
        if (value instanceof LocalTime) {
            ps.setString(index, ((LocalTime) value).format(TM));
            return;
        }
        if (value instanceof java.sql.Time) {
            ps.setString(index, ((java.sql.Time) value).toLocalTime().format(TM));
            return;
        }
        if (value instanceof BigDecimal) {
            ps.setBigDecimal(index, (BigDecimal) value);
            return;
        }
        if (value instanceof Number) {
            ps.setLong(index, ((Number) value).longValue());
            return;
        }
        ps.setString(index, value.toString());
    }

    private void verify(Connection mysql, Connection sqlite, List<String> tables) throws SQLException {
        int failed = 0;
        for (String table : tables) {
            long a = count(mysql, table);
            long b = count(sqlite, table);
            if (a != b) {
                failed++;
                System.out.println("[verify] MISMATCH " + table + " mysql=" + a + " sqlite=" + b);
            } else {
                System.out.println("[verify] OK " + table + " rows=" + a);
            }
        }
        assertEquals(0, failed, "row count mismatch");
    }

    private long count(Connection c, String table) throws SQLException {
        String product = c.getMetaData().getDatabaseProductName().toLowerCase();
        String quoted = product.contains("mysql") ? mq(table) : q(table);
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + quoted)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private String sqliteType(ColumnInfo c) {
        switch (c.dataType) {
            case Types.BIT:
            case Types.BOOLEAN:
            case Types.TINYINT:
            case Types.SMALLINT:
            case Types.INTEGER:
            case Types.BIGINT:
                return "INTEGER";
            case Types.DECIMAL:
            case Types.NUMERIC:
                return "NUMERIC";
            case Types.REAL:
            case Types.FLOAT:
            case Types.DOUBLE:
                return "REAL";
            case Types.DATE:
            case Types.TIME:
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE:
            case Types.TIME_WITH_TIMEZONE:
                return "TEXT";
            case Types.BINARY:
            case Types.VARBINARY:
            case Types.LONGVARBINARY:
            case Types.BLOB:
                return "BLOB";
            default:
                return "TEXT";
        }
    }

    private String sqliteDefault(ColumnInfo c) {
        String d = c.defaultValue;
        if (d == null) {
            return null;
        }
        String v = d.trim();
        if (v.isEmpty() || "NULL".equalsIgnoreCase(v)) {
            return null;
        }
        if (v.toLowerCase().startsWith("b'") && v.endsWith("'")) {
            String bits = v.substring(2, v.length() - 1);
            return bits.contains("1") ? "1" : "0";
        }
        if (v.toUpperCase().contains("CURRENT_TIMESTAMP")) {
            // SQLite 的 CURRENT_TIMESTAMP 是 UTC；这里改用本地时间，避免与历史本地时间相差 8 小时
            if (c.dataType == Types.DATE) {
                return "(date('now','localtime'))";
            }
            if (c.dataType == Types.TIME) {
                return "(time('now','localtime'))";
            }
            return "(datetime('now','localtime'))";
        }
        if (v.matches("-?\\d+(\\.\\d+)?")) {
            return v;
        }
        if (v.startsWith("'") && v.endsWith("'")) {
            return v;
        }
        return "'" + v.replace("'", "''") + "'";
    }

    private String q(String name) {
        return "\"" + name.replace("\"", "\"\"") + "\"";
    }

    /** MySQL 标识符使用反引号 */
    private String mq(String name) {
        return "`" + name.replace("`", "``") + "`";
    }

    private static class ColumnInfo {
        String name;
        String typeName;
        int dataType;
        int size;
        boolean nullable;
        String defaultValue;
        boolean autoIncrement;
        boolean generated;
    }

    private static class IndexInfo {
        final boolean nonUnique;
        final List<String> columns = new ArrayList<>();

        IndexInfo(boolean nonUnique) {
            this.nonUnique = nonUnique;
        }
    }
}
