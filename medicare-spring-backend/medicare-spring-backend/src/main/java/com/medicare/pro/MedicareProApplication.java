package com.medicare.pro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MedicareProApplication {
    public static void main(String[] args) {
        SpringApplication.run(MedicareProApplication.class, args);
    }
}
