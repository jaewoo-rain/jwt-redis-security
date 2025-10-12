package com.example.jwt_redis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class JwtRedisApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtRedisApplication.class, args);
    }

}
