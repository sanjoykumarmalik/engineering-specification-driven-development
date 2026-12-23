package com.example.orders;

import org.springframework.boot.SpringApplication;

public class TestOrderServiceApplication {
    public static void main(String[] args) {
        var db = new TestDatabase();
        System.setProperty("spring.datasource.url",db.url);
        System.setProperty("spring.datasource.username",db.user);
        System.setProperty("spring.datasource.password",db.password);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { db.close(); }
            catch (Exception e) { throw new IllegalStateException(e); }
        }));
        SpringApplication.run(OrderServiceApplication.class,args);
    }
}
