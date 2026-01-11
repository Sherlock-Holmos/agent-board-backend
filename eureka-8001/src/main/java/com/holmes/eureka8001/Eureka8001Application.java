package com.holmes.eureka8001;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@EnableEurekaServer
@SpringBootApplication
public class Eureka8001Application {

    public static void main(String[] args) {
        SpringApplication.run(Eureka8001Application.class, args);
    }

}
