package com.pariys.HealthPlatform.biz.fileservice;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.pariys.HealthPlatform.biz.fileservice.dao.mapper")
public class FileServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileServicesApplication.class, args);
    }

}
