package com.trainticket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TrainTicketingApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrainTicketingApplication.class, args);
    }
}
