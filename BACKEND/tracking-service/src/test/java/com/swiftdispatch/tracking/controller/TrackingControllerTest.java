package com.swiftdispatch.tracking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftdispatch.tracking.dto.AddCheckpointRequest;
import com.swiftdispatch.tracking.dto.CheckpointDto;
import com.swiftdispatch.tracking.dto.TrackingDetailsResponse;
import com.swiftdispatch.tracking.dto.UpdateLocationRequest;
import com.swiftdispatch.tracking.model.CourierTelemetry;
import com.swiftdispatch.tracking.service.JwtService;
import com.swiftdispatch.tracking.service.TrackingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("TrackingController Telemetry & Checkpoint REST Tests")
class TrackingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrackingService trackingService;

    @MockBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/tracking/health returns UP status")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/tracking/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("GET /api/tracking/{trackingId} returns tracking details and smart ETA")
    void testGetTrackingDetails() throws Exception {
        TrackingDetailsResponse res = new TrackingDetailsResponse();
        res.setTrackingId("SWD-8942-IN");
        res.setCurrentStatus("In Transit");
        res.setEstimatedDeliveryTime("2026-12-01 18:30");
        res.setDelayStatus("ON_TIME");

        when(trackingService.getTrackingDetails("SWD-8942-IN")).thenReturn(res);

        mockMvc.perform(get("/api/tracking/SWD-8942-IN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingId").value("SWD-8942-IN"))
                .andExpect(jsonPath("$.delayStatus").value("ON_TIME"));
    }

    @Test
    @DisplayName("POST /api/tracking/{trackingId}/location updates GPS coordinates")
    void testUpdateLocation() throws Exception {
        UpdateLocationRequest req = new UpdateLocationRequest();
        req.setLat(28.4595);
        req.setLng(77.0266);
        req.setCityName("Gurugram");
        req.setCourierId("CR-201");

        CourierTelemetry tel = new CourierTelemetry();
        tel.setId("tel-mock-01");
        tel.setLat(28.4595);
        tel.setLng(77.0266);

        when(trackingService.updateCourierLocation(eq("SWD-8942-IN"), anyDouble(), anyDouble(), anyString(), anyString(), any()))
                .thenReturn(tel);

        mockMvc.perform(post("/api/tracking/SWD-8942-IN/location")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /api/tracking/{trackingId}/checkpoint adds milestone checkpoint")
    void testAddCheckpoint() throws Exception {
        AddCheckpointRequest req = new AddCheckpointRequest();
        req.setTitle("Out for Delivery");
        req.setStatus("Out for Delivery");
        req.setLocation("Sector 29 Hub");

        CheckpointDto dto = new CheckpointDto();
        dto.setId("chk-mock-01");
        dto.setTitle("Out for Delivery");

        when(trackingService.addCheckpoint(eq("SWD-8942-IN"), any(AddCheckpointRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/tracking/SWD-8942-IN/checkpoint")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Out for Delivery"));
    }
}
