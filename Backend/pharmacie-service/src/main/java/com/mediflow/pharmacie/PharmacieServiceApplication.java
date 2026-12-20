package com.mediflow.pharmacie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PharmacieServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PharmacieServiceApplication.class, args);
    }
}
