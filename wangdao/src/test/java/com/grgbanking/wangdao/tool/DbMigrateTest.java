package com.grgbanking.wangdao.tool;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;

/**
 * 验证旧版 MySQL -> 新种子 SQLite 的升级迁移。
 * 前提：旧库 aimodel_doc 在 3307 运行。
 */
public class DbMigrateTest {

    @Test
    void migrateOldDatabase() throws Exception {
        Files.deleteIfExists(Paths.get("target/migrated.db"));
        String url = "jdbc:mysql://127.0.0.1:3307/aimodel_doc"
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true";
        DbMigrateMain.migrate("target/app.db", "target/migrated.db", url, "root", "Xinge@2026");

        try (Connection c = DriverManager.getConnection("jdbc:sqlite:target/migrated.db")) {
            for (String t : new String[]{"write_doc", "write_template", "write_proofread", "sys_file_info", "sys_user"}) {
                try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM \"" + t + "\"")) {
                    rs.next();
                    System.out.println("[migrated] " + t + " = " + rs.getLong(1));
                }
            }
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id,name,create_time,update_time FROM write_proofread ORDER BY id")) {
                while (rs.next()) {
                    System.out.println("[migrated-proofread] id=" + rs.getLong(1) + " name=" + rs.getString(2)
                            + " create=" + rs.getString(3) + " update=" + rs.getString(4));
                }
            }
        }
    }
}
