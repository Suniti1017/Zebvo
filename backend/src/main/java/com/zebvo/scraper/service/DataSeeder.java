package com.zebvo.scraper.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PostService postService;

    public DataSeeder(PostService postService) {
        this.postService = postService;
    }

    @Override
    public void run(String... args) {
        postService.seedIfEmpty();
    }
}
