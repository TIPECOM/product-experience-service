package com.tipecom.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ProductExperienceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductExperienceServiceApplication.class, args);
    }
}
