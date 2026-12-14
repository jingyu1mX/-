package com.camp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 露营地在线预约管理系统 启动类
 */
@SpringBootApplication
@MapperScan("com.camp.mapper")
public class CampSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampSystemApplication.class, args);
    }
}