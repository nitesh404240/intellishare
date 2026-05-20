package com.intellishare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
@SpringBootApplication
@SpringBootConfiguration
@EnableCaching
public class IntelliShareApplication {

    public static void main(String[] args) {

        SpringApplication.run(IntelliShareApplication.class, args);
    }



}
