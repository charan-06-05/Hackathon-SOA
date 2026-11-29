package com.swiftdispatch.shipment.client;

import com.swiftdispatch.shipment.dto.TrackingCheckpointDto;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrackingClient Load-Balanced & Resilience Tests")
class TrackingClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TrackingClient trackingClient;

    @Test
    @DisplayName("getCheckpoints returns list when TRACKING-SERVICE instance is UP")
    void testGetCheckpoints_Success() {
        TrackingCheckpointDto cp = new TrackingCheckpointDto();
        cp.setId("chk-01");
        cp.setTitle("Shipment Booked");

        ResponseEntity<List<TrackingCheckpointDto>> mockResponse = new ResponseEntity<>(List.of(cp), HttpStatus.OK);
        when(restTemplate.exchange(
                eq("http://TRACKING-SERVICE/api/tracking/SWD-8942-IN/history"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(mockResponse);

        List<TrackingCheckpointDto> result = trackingClient.getCheckpoints("SWD-8942-IN");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Shipment Booked");
    }

    @Test
    @DisplayName("getCheckpoints gracefully returns empty list when TRACKING-SERVICE is unavailable (503 Service Unavailable)")
    void testGetCheckpoints_ServiceUnavailable_GracefulFallback() {
        when(restTemplate.exchange(
                eq("http://TRACKING-SERVICE/api/tracking/SWD-8942-IN/history"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE, "Tracking Service Down"));

        List<TrackingCheckpointDto> result = trackingClient.getCheckpoints("SWD-8942-IN");
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getCheckpoints gracefully returns empty list on network failure (ResourceAccessException)")
    void testGetCheckpoints_ResourceAccessException_GracefulFallback() {
        when(restTemplate.exchange(
                eq("http://TRACKING-SERVICE/api/tracking/SWD-8942-IN/history"),
                eq(HttpMethod.GET),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new ResourceAccessException("Connection refused to TRACKING-SERVICE"));

        List<TrackingCheckpointDto> result = trackingClient.getCheckpoints("SWD-8942-IN");
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("initializeTracking does not crash caller when TRACKING-SERVICE is unavailable")
    void testInitializeTracking_ServiceUnavailable_Resilience() {
        when(restTemplate.postForObject(
                eq("http://TRACKING-SERVICE/api/tracking/SWD-8942-IN/checkpoint"),
                any(),
                eq(Void.class)
        )).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE, "Down"));

        assertDoesNotThrow(() -> trackingClient.initializeTracking("SWD-8942-IN", "Mumbai Hub", 19.0, 72.8));
    }

    @Test
    @DisplayName("updateStatusCheckpoint does not crash caller when TRACKING-SERVICE is unavailable")
    void testUpdateStatusCheckpoint_ServiceUnavailable_Resilience() {
        when(restTemplate.postForObject(
                eq("http://TRACKING-SERVICE/api/tracking/SWD-8942-IN/checkpoint"),
                any(),
                eq(Void.class)
        )).thenThrow(new ResourceAccessException("Service unreachable"));

        assertDoesNotThrow(() -> trackingClient.updateStatusCheckpoint("SWD-8942-IN", "In Transit", "Pune", "On route", 18.5, 73.8));
    }
}
