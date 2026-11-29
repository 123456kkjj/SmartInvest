package com.grgbanking.wangdao.tool;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 旧版 MySQL -> 新版 SQLite 数据迁移。
 *
 * 以新种子库为骨架（保证新表结构/默认值/新增列齐全），把旧库中同名列的数据复制进去：
 * INSERT OR REPLACE，旧数据优先，种子库中旧库没有的新行保留。
 *
 * 运行方式（由 start-services.bat 在首次升级启动时调用）：
 * java -jar smartinvest.jar --migrate-db --mysql-db=aimodel_doc --seed=db/app.db --out=data/app.db
 */
public final class DbMigrateMain {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TM = DateTimeFormatter.ofPattern("HH:mm:ss");

    private DbMigrateMain() {
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> o = parse(args);
        String seed = o.getOrDefault("seed", "db/app.db");
        String out = o.getOrDefault("out", "data/app.db");
        String db = o.getOrDefault("mysql-db", "aimodel_doc");
        String url = o.getOrDefault("mysql-url",
                "jdbc:mysql://127.0.0.1:3307/" + db
                        + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
        String user = o.getOrDefault("mysql-user", "root");
        String pass = o.getOrDefault("mysql-password", "Xinge@2026");
        migrate(seed, out, url, user, pass);
    }

    public static void migrate(String seed, String out, String mysqlUrl, String mysqlUser, String mysqlPass)
            throws Exception {
        Path seedPath = Paths.get(seed).toAbsolutePath();
        Path outPath = Paths.get(out).toAbsolutePath();
        if (!Files.exists(seedPath)) {
            throw new IllegalStateException("种子库不存在: " + seedPath);
        }
        if (Files.exists(outPath)) {
            System.out.println("[migrate] 目标已存在，跳过: " + outPath);
            return;
        }
        if (outPath.getParent() != null) {
            Files.createDirectories(outPath.getParent());
        }
        Files.copy(seedPath, outPath, StandardCopyOption.REPLACE_EXISTING);

        try (Connection mysql = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPass);
             Connection sqlite = DriverManager.getConnection("jdbc:sqlite:" + outPath.toString().replace('\\', '/'))) {
            try (Statement st = sqlite.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute("PRAGMA busy_timeout=8000");
                st.execute("PRAGMA synchronous=NORMAL");
            }
            List<String> tables = listTables(mysql);
            System.out.println("[migrate] 旧库表数=" + tables.size() + " 输出=" + outPath);
            for (String table : tables) {
                migrateTable(mysql, sqlite, table);
            }
            verify(mysql, sqlite, tables);
            try (Statement st = sqlite.createStatement()) {
                st.execute("PRAGMA wal_checkpoint(TRUNCATE)");
                st.execute("PRAGMA journal_mode=DELETE");
            }
        }
        System.out.println("[migrate] DONE: " + outPath);
    }

    private static void migrateTable(Connection mysql, Connection sqlite, String table) throws SQLException {
        Set<String> sqliteCols = sqliteColumns(sqlite, table);
        if (sqliteCols.isEmpty()) {
            System.out.println("[migrate] skip (无目标表): " + table);
            return;
        }
        List<ColumnInfo> columns = readColumns(mysql, table);
        List<ColumnInfo> common = columns.stream()
                .filter(c -> !c.generated && sqliteCols.contains(c.name.toLowerCase()))
                .collect(Collectors.toList());
        if (common.isEmpty()) {
            System.out.println("[migrate] skip (无共同列): " + table);
            return;
        }
        String select = "SELECT " + common.stream().map(c -> mq(c.name)).collect(Collectors.joining(", "))
                + " FROM " + mq(table);
        String insert = "INSERT OR REPLACE INTO " + q(table) + " ("
                + common.stream().map(c -> q(c.name)).collect(Collectors.joining(", "))
                + ") VALUES (" + common.stream().map(c -> "?").collect(Collectors.joining(", ")) + ")";
        long rows = 0;
        try (Statement st = mysql.createStatement(); ResultSet rs = st.executeQuery(select)) {
            sqlite.setAutoCommit(false);
            PreparedStatement ps = sqlite.prepareStatement(insert);
            try {
                while (rs.next()) {
                    for (int i = 0; i < common.size(); i++) {
                        bind(ps, i + 1, common.get(i), rs.getObject(i + 1));
                    }
                    ps.addBatch();
                    rows++;
                    if (rows % 500 == 0) {
                        ps.executeBatch();
                    }
                }
                ps.executeBatch();
            } finally {
                ps.close();
            }
            sqlite.commit();
            sqlite.setAutoCommit(true);
        } catch (SQLException e) {
            try {
                sqlite.rollback();
                sqlite.setAutoCommit(true);
            } catch (SQLException ignore) {
            }
            throw e;
        }
        System.out.println("[migrate] " + table + " copied=" + rows + " commonCols=" + common.size());
    }

    private static Set<String> sqliteColumns(Connection sqlite, String table) throws SQLException {
        Set<String> cols = new LinkedHashSet<>();
        try (Statement st = sqlite.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + q(table) + ")")) {
            while (rs.next()) {
                cols.add(rs.getString("name").toLowerCase());
            }
        }
        return cols;
    }

    private static List<String> listTables(Connection mysql) throws SQLException {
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

    private static List<ColumnInfo> readColumns(Connection mysql, String table) throws SQLException {
        Map<String, String> extras = new HashMap<>();
        try (PreparedStatement ps = mysql.prepareStatement(
                "SELECT COLUMN_NAME, EXTRA FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=?")) {
            ps.setString(1, table);
            try (ResultSet er = ps.executeQuery()) {
                while (er.next()) {
                    extras.put(er.getString(1), er.getString(2));
                }
            }
        }
        List<ColumnInfo> columns = new ArrayList<>();
        try (ResultSet rs = mysql.getMetaData().getColumns(mysql.getCatalog(), null, table, "%")) {
            while (rs.next()) {
                ColumnInfo c = new ColumnInfo();
                c.name = rs.getString("COLUMN_NAME");
                c.typeName = rs.getString("TYPE_NAME");
                c.dataType = rs.getInt("DATA_TYPE");
                String extra = extras.get(c.name);
                if (extra != null) {
                    String upper = extra.toUpperCase();
                    c.generated = upper.contains("VIRTUAL GENERATED") || upper.contains("STORED GENERATED");
                }
                columns.add(c);
            }
        }
        return columns;
    }

    private static void bind(PreparedStatement ps, int index, ColumnInfo c, Object value) throws SQLException {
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

    private static void verify(Connection mysql, Connection sqlite, List<String> tables) throws SQLException {
        int failed = 0;
        Set<String> mustPreserve = new HashSet<>(Arrays.asList(
                "write_doc", "write_template", "write_proofread", "write_sentence", "sys_file_info",
                "write_material", "write_image", "write_image_library", "chat_library", "kb_node"));
        for (String t : tables) {
            long m = count(mysql, t);
            long s = count(sqlite, t);
            if (mustPreserve.contains(t) && s < m) {
                failed++;
                System.out.println("[verify] MISSING " + t + " mysql=" + m + " sqlite=" + s);
            } else {
                System.out.println("[verify] OK " + t + " mysql=" + m + " sqlite=" + s);
            }
        }
        if (failed > 0) {
            throw new IllegalStateException("迁移后业务表行数不足，失败表数=" + failed);
        }
    }

    private static long count(Connection c, String table) throws SQLException {
        String product = c.getMetaData().getDatabaseProductName().toLowerCase();
        String quoted = product.contains("mysql") ? mq(table) : q(table);
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + quoted)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private static Map<String, String> parse(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (String a : args) {
            if (a == null || !a.startsWith("--")) {
                continue;
            }
            String s = a.substring(2);
            int i = s.indexOf('=');
            if (i > 0) {
                map.put(s.substring(0, i), s.substring(i + 1));
            } else {
                map.put(s, "true");
            }
        }
        return map;
    }

    private static String q(String name) {
        return "\"" + name.replace("\"", "\"\"") + "\"";
    }

    private static String mq(String name) {
        return "`" + name.replace("`", "``") + "`";
    }

    private static class ColumnInfo {
        String name;
        String typeName;
        int dataType;
        boolean generated;
    }
}
