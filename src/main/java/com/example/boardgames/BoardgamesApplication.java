package com.example.boardgames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BoardgamesApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoardgamesApplication.class, args);
    }
}
