package com.campusjob;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campusjob.mapper")
public class CampusJobApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusJobApplication.class, args);
    }
}