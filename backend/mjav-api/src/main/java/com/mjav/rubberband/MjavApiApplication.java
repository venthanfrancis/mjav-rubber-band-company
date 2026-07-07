package com.mjav.rubberband;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class MjavApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MjavApiApplication.class, args);
    }
}