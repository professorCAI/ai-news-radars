package com.newsradar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * AI 资讯雷达 —— 启动类
 * 启动后访问 http://localhost:8080/api/ping ，返回 pong 即成功。
 */
@SpringBootApplication
@EnableScheduling
public class AiNewsRadarApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiNewsRadarApplication.class, args);
    }
}
