package com.jasper;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author jasper
 * @since 2026-12-20 18:27:34 <br>
 */
@SpringBootApplication
@MapperScan(basePackages = "com.jasper.mapper")
public class MybatisBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(MybatisBootApplication.class, args);
    }
}
