package com.devdrop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class DevDropApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevDropApplication.class, args);
    }
}
