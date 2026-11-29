package com.grgbanking.wangdao;

import com.grgbanking.wangdao.tool.DbMigrateMain;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Arrays;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@EnableScheduling
@EnableAsync
@SpringBootApplication
@MapperScan({"com.grgbanking.wangdao.mapper", "com.grgbanking.wangdao.wudao.mapper",
        "com.grgbanking.wangdao.agent.memory.mapper"})
@EnableCaching
public class ApplicationMain {
    public static void main(String[] args) {
        // 升级工具入口：旧版 MySQL -> SQLite，不启动 Spring（由 start-services.bat 在首启调用）
        if (Arrays.asList(args).contains("--migrate-db")) {
            try {
                DbMigrateMain.main(args);
            } catch (Exception e) {
                e.printStackTrace();
                System.exit(1);
            }
            return;
        }
        SpringApplication.run(ApplicationMain.class, args);
    }
}
