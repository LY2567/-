package com.campus.pet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PetBoardingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetBoardingApplication.class, args);
    }
}
