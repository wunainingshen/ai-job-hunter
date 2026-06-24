package com.jobhunter;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.jobhunter.mapper")
public class AiJobHunterApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiJobHunterApplication.class, args);
        System.out.println("============================================");
        System.out.println("  AI Job Hunter 启动成功!");
        System.out.println("  API文档: http://localhost:8080/api");
        System.out.println("============================================");
    }
}
