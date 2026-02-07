package com.zcps.school;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 赵村中心小学管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.zcps.school.mapper")
public class SchoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(SchoolApplication.class, args);
        System.out.println("============================================");
        System.out.println("    赵村中心小学管理系统启动成功!");
        System.out.println("    访问地址: http://localhost:8080");
        System.out.println("============================================");
    }
}
