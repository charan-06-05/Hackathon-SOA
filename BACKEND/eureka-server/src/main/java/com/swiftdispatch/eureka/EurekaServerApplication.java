package com.swiftdispatch.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * SwiftDispatch Logistics - Service Registry & Discovery Server
 *
 * Runs on port 8761. All backend microservices register here,
 * enabling dynamic routing and load balancing through the API Gateway.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
