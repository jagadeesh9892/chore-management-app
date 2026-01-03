package com.choreapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChoreManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChoreManagementApplication.class, args);
    }

}
