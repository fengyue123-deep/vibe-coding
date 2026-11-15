package com.smart.campus.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 管理端服务启动类
 * 扫描范围覆盖 com.smart（common 公共类 + admin 自身），Mapper 指向 common 的泛型 Mapper。
 */
@SpringBootApplication(scanBasePackages = "com.smart")
@MapperScan("com.smart.campus.mapper")
@EnableScheduling
public class SmartCampusAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartCampusAdminApplication.class, args);
    }
}