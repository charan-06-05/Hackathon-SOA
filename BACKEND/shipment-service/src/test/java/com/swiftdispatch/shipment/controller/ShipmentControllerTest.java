package com.swiftdispatch.shipment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftdispatch.shipment.dto.ShipmentResponse;
import com.swiftdispatch.shipment.dto.UpdateEtaRequest;
import com.swiftdispatch.shipment.service.JwtService;
import com.swiftdispatch.shipment.service.ShipmentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ShipmentController Integration & Smart ETA Tests")
class ShipmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShipmentService shipmentService;

    @MockBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/shipments/health returns UP status")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/shipments/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @WithMockUser(username = "admin@swiftdispatch.io", roles = {"ADMIN"})
    @DisplayName("GET /api/shipments/delayed returns list of delayed consignments")
    void testGetDelayedShipments() throws Exception {
        ShipmentResponse mockDelayed = new ShipmentResponse();
        when(shipmentService.getDelayedShipments(any())).thenReturn(List.of(mockDelayed));

        mockMvc.perform(get("/api/shipments/delayed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("PUT /api/shipments/{id}/eta updates dynamic delivery metrics")
    void testUpdateEta() throws Exception {
        UpdateEtaRequest req = new UpdateEtaRequest(
                "2026-12-03 14:00",
                "DELAYED",
                120,
                245.0,
                42.0,
                "Heavy traffic on bypass"
        );

        ShipmentResponse res = new ShipmentResponse();
        when(shipmentService.updateEta(eq("SWD-8942-IN"), any(UpdateEtaRequest.class))).thenReturn(res);

        mockMvc.perform(put("/api/shipments/SWD-8942-IN/eta")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/shipments/track/{trackingId} public guest lookup allows permitAll")
    void testTrackShipmentPublic() throws Exception {
        ShipmentResponse res = new ShipmentResponse();
        when(shipmentService.getShipment("SWD-8942-IN")).thenReturn(res);

        mockMvc.perform(get("/api/shipments/track/SWD-8942-IN"))
                .andExpect(status().isOk());
    }
}
