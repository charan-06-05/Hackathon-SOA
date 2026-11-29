package com.swiftdispatch.tracking.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShipmentServiceClient Load-Balanced & Resilience Tests")
class ShipmentServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ShipmentServiceClient shipmentServiceClient;

    @Test
    @DisplayName("getShipmentDetails returns data when SHIPMENT-SERVICE instance is UP")
    void testGetShipmentDetails_Success() {
        Map<String, Object> mockBody = Map.of("trackingId", "SWD-8942-IN", "status", "Pending");
        ResponseEntity<Map<String, Object>> res = new ResponseEntity<>(mockBody, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("http://SHIPMENT-SERVICE/api/shipments/track/SWD-8942-IN"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(res);

        Map<String, Object> details = shipmentServiceClient.getShipmentDetails("SWD-8942-IN");
        assertThat(details).isNotNull();
        assertThat(details.get("trackingId")).isEqualTo("SWD-8942-IN");
    }

    @Test
    @DisplayName("getShipmentDetails returns null gracefully when SHIPMENT-SERVICE is unavailable (503 Service Unavailable)")
    void testGetShipmentDetails_ServiceUnavailable_GracefulFallback() {
        when(restTemplate.exchange(
                eq("http://SHIPMENT-SERVICE/api/shipments/track/SWD-8942-IN"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE, "Shipment Service Down"));

        Map<String, Object> details = shipmentServiceClient.getShipmentDetails("SWD-8942-IN");
        assertThat(details).isNull();
    }

    @Test
    @DisplayName("getShipmentDetails returns null gracefully on network failure (ResourceAccessException)")
    void testGetShipmentDetails_ResourceAccessException_GracefulFallback() {
        when(restTemplate.exchange(
                eq("http://SHIPMENT-SERVICE/api/shipments/track/SWD-8942-IN"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new ResourceAccessException("Connection refused to SHIPMENT-SERVICE"));

        Map<String, Object> details = shipmentServiceClient.getShipmentDetails("SWD-8942-IN");
        assertThat(details).isNull();
    }

    @Test
    @DisplayName("syncStatusToShipment does not crash caller when SHIPMENT-SERVICE is down")
    void testSyncStatusToShipment_ServiceUnavailable_Resilience() {
        doThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE, "Down"))
                .when(restTemplate).put(eq("http://SHIPMENT-SERVICE/api/shipments/SWD-8942-IN/status"), any());

        assertDoesNotThrow(() -> shipmentServiceClient.syncStatusToShipment("SWD-8942-IN", "Delivered", "Home", 28.46, 77.05));
    }
}
