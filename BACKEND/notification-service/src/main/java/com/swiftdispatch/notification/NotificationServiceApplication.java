package com.swiftdispatch.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * SwiftDispatch Logistics - Notification & Alerting Service
 *
 * Runs on port 8084. Manages customer, courier, and admin event-driven
 * delivery status alerts, assignment notifications, and read state.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
