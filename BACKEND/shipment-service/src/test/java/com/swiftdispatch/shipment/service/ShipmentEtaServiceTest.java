package com.swiftdispatch.shipment.service;

import com.swiftdispatch.shipment.client.NotificationClient;
import com.swiftdispatch.shipment.client.TrackingClient;
import com.swiftdispatch.shipment.dto.ShipmentResponse;
import com.swiftdispatch.shipment.dto.UpdateEtaRequest;
import com.swiftdispatch.shipment.model.*;
import com.swiftdispatch.shipment.repository.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Shipment Smart Delivery ETA & Delay Alert System Tests")
class ShipmentEtaServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private TrackingClient trackingClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private ShipmentService shipmentService;

    private Shipment sampleShipment;

    @BeforeEach
    void setUp() {
        sampleShipment = new Shipment();
        sampleShipment.setId("shp-eta-01");
        sampleShipment.setTrackingId("SWD-8942-IN");
        sampleShipment.setCustomerId("CUST-1001");
        sampleShipment.setCustomerName("Rajesh Sharma");
        sampleShipment.setCustomerEmail("rajesh@example.com");
        sampleShipment.setBookingDate("2026-11-29");
        sampleShipment.setExpectedDelivery("2026-12-02");
        sampleShipment.setStatus(ShipmentStatus.IN_TRANSIT);
        sampleShipment.setDelayStatus("ON_TIME");
        sampleShipment.setDelayMinutes(0);
        sampleShipment.setRemainingDistanceKm(250.0);
        sampleShipment.setEstimatedSpeedKmph(45.0);
    }

    @Test
    @DisplayName("updateEta updates dynamic delivery fields and dispatches delay notification when DELAYED")
    void testUpdateEta_DispatchesDelayAlert() {
        when(shipmentRepository.findById("SWD-8942-IN")).thenReturn(Optional.of(sampleShipment));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        UpdateEtaRequest req = new UpdateEtaRequest(
                "2026-12-03 14:00",
                "DELAYED",
                180,
                310.5,
                38.0,
                "Transit congestion along expressway"
        );

        ShipmentResponse res = shipmentService.updateEta("SWD-8942-IN", req);

        assertThat(res).isNotNull();
        assertThat(res.getEstimatedDeliveryTime()).isEqualTo("2026-12-03 14:00");
        assertThat(res.getDelayStatus()).isEqualTo("DELAYED");
        assertThat(res.getDelayMinutes()).isEqualTo(180);
        assertThat(res.isDelayed()).isTrue();
        assertThat(res.getRemainingDistanceKm()).isEqualTo(310.5);

        // Verify delay notification was sent to Notification Service
        verify(notificationClient).sendNotification(
                contains("Delay Alert"),
                contains("Transit congestion"),
                eq("delay_alert"),
                eq("customer"),
                eq("SWD-8942-IN"),
                eq("CUST-1001")
        );
    }

    @Test
    @DisplayName("getDelayedShipments returns only delayed consignments for Admin view")
    void testGetDelayedShipments_AdminView() {
        sampleShipment.setDelayStatus("DELAYED");
        sampleShipment.setDelayMinutes(90);

        when(shipmentRepository.findByDelayStatusIn(anyList())).thenReturn(List.of(sampleShipment));

        Authentication auth = mock(Authentication.class);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))).when(auth).getAuthorities();
        when(auth.getName()).thenReturn("admin@swiftdispatch.io");

        List<ShipmentResponse> delayed = shipmentService.getDelayedShipments(auth);
        assertThat(delayed).hasSize(1);
        assertThat(delayed.get(0).getDelayStatus()).isEqualTo("DELAYED");
        assertThat(delayed.get(0).getTrackingId()).isEqualTo("SWD-8942-IN");
    }
}
