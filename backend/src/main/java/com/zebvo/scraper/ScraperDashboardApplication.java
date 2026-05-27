package com.zebvo.scraper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class ScraperDashboardApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScraperDashboardApplication.class, args);
    }
}
