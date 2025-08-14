package com.couple.website;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
public class CoupleWebsiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoupleWebsiteApplication.class, args);
    }
}