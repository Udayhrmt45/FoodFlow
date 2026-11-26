package com.foodordering.food_ordering_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseProfileLogger implements ApplicationRunner {

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @Override
    public void run(ApplicationArguments args) {

        System.out.println("--------------------------------");
        System.out.println("Active Profile: " + activeProfile);
        System.out.println("--------------------------------");
    }
}