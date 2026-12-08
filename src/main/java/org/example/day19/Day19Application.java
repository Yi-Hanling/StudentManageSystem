package org.example.day19;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
@MapperScan("org.example.day19.mapper")
public class Day19Application {

    public static void main(String[] args) {
        SpringApplication.run(Day19Application.class, args);
    }
}
