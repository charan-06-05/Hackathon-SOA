package com.swiftdispatch.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * SwiftDispatch Logistics - API Gateway
 *
 * Runs on port 8080. Single entry point for frontend and mobile clients.
 * Handles load-balanced routing, CORS, and centralized JWT validation.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
