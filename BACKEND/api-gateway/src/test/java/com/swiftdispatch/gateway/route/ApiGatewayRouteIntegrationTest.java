package com.swiftdispatch.gateway.route;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@DisplayName("API Gateway Route & Filter Integration Tests")
class ApiGatewayRouteIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private RouteLocator routeLocator;

    @Test
    @DisplayName("Verify routes are properly registered in RouteLocator")
    void testRoutesRegistered() {
        assertThat(routeLocator.getRoutes().collectList().block())
                .isNotNull()
                .isNotEmpty();
    }

    @Test
    @DisplayName("Protected shipment route without token returns 401 Unauthorized")
    void testProtectedShipmentRouteWithoutTokenReturns401() {
        webTestClient.get()
                .uri("/api/shipments")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.error").isEqualTo("Missing Authorization header");
    }

    @Test
    @DisplayName("Protected notifications route without token returns 401 Unauthorized")
    void testProtectedNotificationsRouteWithoutTokenReturns401() {
        webTestClient.get()
                .uri("/api/notifications")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.error").isEqualTo("Missing Authorization header");
    }

    @Test
    @DisplayName("Protected route with malformed authorization header returns 401")
    void testMalformedAuthorizationHeaderReturns401() {
        webTestClient.get()
                .uri("/api/shipments/SHP-TEST")
                .header("Authorization", "InvalidHeaderValue")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.error").isEqualTo("Authorization header must be Bearer token");
    }
}
