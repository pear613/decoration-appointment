package com.decoration;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.decoration.mapper")
public class DecorationApplication {
    public static void main(String[] args) {
        SpringApplication.run(DecorationApplication.class, args);
    }
}
