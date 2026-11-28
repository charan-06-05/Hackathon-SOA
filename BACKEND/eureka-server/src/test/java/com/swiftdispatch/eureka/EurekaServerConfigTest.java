package com.swiftdispatch.eureka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.netflix.eureka.server.EurekaServerConfigBean;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Eureka Server Configuration & Discovery Tests")
class EurekaServerConfigTest {

    @Autowired
    private Environment environment;

    @Autowired(required = false)
    private EurekaServerConfigBean eurekaServerConfigBean;

    @Test
    @DisplayName("Verify Eureka server port is configured to 8761")
    void testEurekaServerPortConfiguration() {
        String port = environment.getProperty("server.port");
        assertEquals("8761", port, "Eureka Server should be configured to run on port 8761");
    }

    @Test
    @DisplayName("Verify Eureka server standalone client configuration")
    void testEurekaStandaloneClientSettings() {
        String registerWithEureka = environment.getProperty("eureka.client.register-with-eureka");
        String fetchRegistry = environment.getProperty("eureka.client.fetch-registry");

        assertEquals("false", registerWithEureka, "Eureka Server should not register with itself");
        assertEquals("false", fetchRegistry, "Eureka Server should not fetch registry from peers in standalone mode");
    }

    @Test
    @DisplayName("Verify self-preservation mode is disabled for fast eviction")
    void testSelfPreservationConfiguration() {
        String selfPreservation = environment.getProperty("eureka.server.enable-self-preservation");
        assertEquals("false", selfPreservation, "Self-preservation should be disabled for real-time telemetry testing");
    }

    @Test
    @DisplayName("Verify Eureka server config bean is loaded into application context")
    void testEurekaServerConfigBeanLoaded() {
        assertThat(eurekaServerConfigBean).isNotNull();
    }
}
