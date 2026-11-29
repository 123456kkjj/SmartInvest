package com.grgbanking.wangdao.tool;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 校验 Mapper 中改写后的 SQLite 语法（GROUP_CONCAT / INSTR / LIKE ||）。
 */
public class SqliteSqlTest {

    @Test
    void syntax() throws Exception {
        String path = System.getProperty("sqlite.path",
                System.getenv().getOrDefault("SQLITE_PATH", "target/app.db"));
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + path)) {
            run(c, "用户 modelAuth",
                    "SELECT u.id, GROUP_CONCAT(m.model_name) AS modelAuth " +
                            "FROM sys_user u LEFT JOIN chat_auth a ON u.id = a.user_id " +
                            "LEFT JOIN chat_model m ON a.model_id = m.id GROUP BY u.id");
            run(c, "句子分类名",
                    "SELECT GROUP_CONCAT(DISTINCT '父' || '-' || '子') AS names FROM (SELECT 1)");
            run(c, "句子分类 id",
                    "SELECT GROUP_CONCAT(DISTINCT x) AS ids FROM (SELECT 1 x UNION ALL SELECT 2)");
            run(c, "FIND_IN_SET 等价",
                    "SELECT instr(',' || replace('a b c', ' ', ',') || ',', ',' || 'b' || ',') > 0 AS hit");
            run(c, "LIKE ||",
                    "SELECT 'hello' LIKE '%' || 'ell' || '%' AS hit");
            run(c, "路径前缀",
                    "SELECT 'a/b/c' LIKE 'a/b' || '%' AS hit");
            run(c, "知识库自连接",
                    "SELECT a.id FROM kb_node a LEFT JOIN kb_node t ON a.node_type = 2 AND a.path LIKE t.path || '%' LIMIT 1");
        }
    }

    private void run(Connection c, String name, String sql) throws Exception {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            StringBuilder sb = new StringBuilder();
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= cols; i++) {
                    sb.append(rs.getObject(i)).append(i < cols ? " | " : "");
                }
                sb.append("; ");
            }
            System.out.println("[sql] OK " + name + " -> " + sb);
        }
    }
}
