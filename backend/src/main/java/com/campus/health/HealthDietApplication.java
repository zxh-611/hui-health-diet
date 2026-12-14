package com.campus.health;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 个性化健康饮食系统启动类
 */
@SpringBootApplication
@MapperScan("com.campus.health.mapper")
public class HealthDietApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthDietApplication.class, args);
    }
}
