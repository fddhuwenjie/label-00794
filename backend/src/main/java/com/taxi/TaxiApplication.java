package com.taxi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 湛江出租车管理系统启动类
 * 基于SSM架构: Spring + Spring MVC + MyBatis
 */
@SpringBootApplication
@MapperScan("com.taxi.mapper")
@EnableScheduling
public class TaxiApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaxiApplication.class, args);
    }
}
