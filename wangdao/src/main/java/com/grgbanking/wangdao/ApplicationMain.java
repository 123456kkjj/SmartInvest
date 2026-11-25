package com.grgbanking.wangdao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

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
        SpringApplication.run(ApplicationMain.class,args);
    }
}
