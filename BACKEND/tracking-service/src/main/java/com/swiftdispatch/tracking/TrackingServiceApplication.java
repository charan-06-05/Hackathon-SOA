package com.swiftdispatch.tracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * SwiftDispatch Logistics - Real-Time Telemetry & Tracking Service
 *
 * Runs on port 8083. Manages checkpoint milestones, courier GPS coordinates,
 * delivery telemetry, and location history.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class TrackingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrackingServiceApplication.class, args);
    }
}
