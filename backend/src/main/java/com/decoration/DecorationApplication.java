package com.decoration;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.decoration.mapper")
@EnableCaching
public class DecorationApplication {
    public static void main(String[] args) {
        SpringApplication.run(DecorationApplication.class, args);
    }
}
