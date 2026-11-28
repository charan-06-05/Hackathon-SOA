package com.swiftdispatch.shipment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * SwiftDispatch Logistics - Shipment Lifecycle Service
 *
 * Runs on port 8082. Manages shipment booking, courier assignment,
 * status updates, and tracking ID generation.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ShipmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShipmentServiceApplication.class, args);
    }
}
