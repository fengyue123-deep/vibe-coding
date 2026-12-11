package com.smart.campus.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 用户端服务启动类
 * 扫描范围覆盖 com.smart（common 公共类 + web 自身），Mapper 指向 common 的泛型 Mapper。
 * 开启定时任务，用于学习上报的批量落库。
 */
@SpringBootApplication(scanBasePackages = "com.smart")
@MapperScan("com.smart.campus.mapper")
@EnableScheduling
public class SmartCampusWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartCampusWebApplication.class, args);
    }
}
