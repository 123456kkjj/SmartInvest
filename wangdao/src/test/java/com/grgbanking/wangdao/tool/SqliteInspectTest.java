package com.grgbanking.wangdao.tool;

import org.junit.jupiter.api.Test;

import java.sql.*;

public class SqliteInspectTest {
    @Test
    void inspect() throws Exception {
        String path = System.getProperty("sqlite.path", "target/app.db");
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + path)) {
            System.out.println("sqlite=" + c.getMetaData().getDatabaseProductVersion());
            for (String t : new String[]{"write_sentence", "write_proofread", "write_template", "write_doc"}) {
                System.out.println("== " + t);
                try (ResultSet r = c.createStatement().executeQuery("PRAGMA table_info('" + t + "')")) {
                    StringBuilder sb = new StringBuilder();
                    while (r.next()) {
                        sb.append(r.getString("name")).append('(').append(r.getString("type")).append(") ");
                    }
                    System.out.println(sb);
                }
            }
        }
    }
}
