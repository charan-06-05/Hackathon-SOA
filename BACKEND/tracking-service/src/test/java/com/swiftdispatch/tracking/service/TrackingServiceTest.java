package com.swiftdispatch.tracking.service;

import com.swiftdispatch.tracking.client.NotificationServiceClient;
import com.swiftdispatch.tracking.client.ShipmentServiceClient;
import com.swiftdispatch.tracking.dto.AddCheckpointRequest;
import com.swiftdispatch.tracking.dto.CheckpointDto;
import com.swiftdispatch.tracking.dto.TrackingDetailsResponse;
import com.swiftdispatch.tracking.model.CourierTelemetry;
import com.swiftdispatch.tracking.model.TrackingCheckpoint;
import com.swiftdispatch.tracking.repository.CourierTelemetryRepository;
import com.swiftdispatch.tracking.repository.TrackingCheckpointRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackingServiceTest {

    @Mock
    private TrackingCheckpointRepository checkpointRepository;

    @Mock
    private CourierTelemetryRepository telemetryRepository;

    @Mock
    private ShipmentServiceClient shipmentClient;

    @Mock
    private NotificationServiceClient notificationClient;

    @InjectMocks
    private TrackingService trackingService;

    private TrackingCheckpoint sampleCheckpoint;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        sampleCheckpoint = new TrackingCheckpoint();
        sampleCheckpoint.setId("chk-001");
        sampleCheckpoint.setTrackingId("SWD-8942-IN");
        sampleCheckpoint.setStatus("Out for Delivery");
        sampleCheckpoint.setTitle("Out for Delivery");
        sampleCheckpoint.setLocation("Gurugram Sector 29");
        sampleCheckpoint.setDescription("Courier is arriving");
        sampleCheckpoint.setCompleted(true);
        sampleCheckpoint.setCurrent(true);
        sampleCheckpoint.setLat(28.4650);
        sampleCheckpoint.setLng(77.0500);
        sampleCheckpoint.setTimestamp("Today, 10:00 AM");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    void testAddCheckpoint_Success() {
        AddCheckpointRequest req = new AddCheckpointRequest();
        req.setTitle("Delivered");
        req.setStatus("Delivered");
        req.setLocation("Customer Residence");
        req.setDescription("Delivered safely to recipient");
        req.setLat(28.4655);
        req.setLng(77.0510);

        when(checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc("SWD-8942-IN"))
                .thenReturn(Collections.singletonList(sampleCheckpoint));
        when(checkpointRepository.save(any(TrackingCheckpoint.class))).thenAnswer(i -> i.getArgument(0));

        CheckpointDto dto = trackingService.addCheckpoint("SWD-8942-IN", req);

        assertNotNull(dto);
        assertEquals("Delivered", dto.getTitle());
        assertTrue(dto.isCompleted());
        verify(notificationClient).sendMilestoneAlert(eq("SWD-8942-IN"), eq("Delivered"), eq("Customer Residence"));
    }

    @Test
    void testGetCheckpointHistory_Success() {
        when(checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc("SWD-8942-IN"))
                .thenReturn(Collections.singletonList(sampleCheckpoint));

        List<CheckpointDto> list = trackingService.getCheckpointHistory("SWD-8942-IN");

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("SWD-8942-IN", sampleCheckpoint.getTrackingId());
    }

    @Test
    void testUpdateCourierLocation_Success() {
        CourierTelemetry tel = new CourierTelemetry();
        tel.setId("tel-001");
        tel.setTrackingId("SWD-8942-IN");
        tel.setLat(28.4650);
        tel.setLng(77.0500);
        tel.setCityName("Gurugram");

        when(telemetryRepository.save(any(CourierTelemetry.class))).thenReturn(tel);

        CourierTelemetry saved = trackingService.updateCourierLocation("SWD-8942-IN", 28.4650, 77.0500, "Gurugram", "CR-201", "browser-gps");

        assertNotNull(saved);
        assertEquals(28.4650, saved.getLat());
        assertEquals("Gurugram", saved.getCityName());
    }

    @Test
    void testGetTrackingDetails_CombinesTelemetryAndCheckpoints() {
        when(checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc("SWD-8942-IN"))
                .thenReturn(Collections.singletonList(sampleCheckpoint));
        when(telemetryRepository.findTopByTrackingIdIgnoreCaseOrderByUpdatedAtDesc("SWD-8942-IN"))
                .thenReturn(Optional.empty());

        TrackingDetailsResponse res = trackingService.getTrackingDetails("SWD-8942-IN");

        assertNotNull(res);
        assertEquals("SWD-8942-IN", res.getTrackingId());
        assertEquals("Out for Delivery", res.getCurrentStatus());
        assertEquals(1, res.getCheckpoints().size());
    }

    @Test
    void testUpdateStatus_SyncsWithShipmentClient() {
        when(checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc("SWD-8942-IN"))
                .thenReturn(Collections.singletonList(sampleCheckpoint));
        when(checkpointRepository.save(any(TrackingCheckpoint.class))).thenAnswer(i -> i.getArgument(0));

        CheckpointDto dto = trackingService.updateStatus("SWD-8942-IN", "Delivered", "Customer Home", "Signed by recipient", 28.46, 77.05);

        assertNotNull(dto);
        assertEquals("Delivered", dto.getStatus());
        verify(shipmentClient).syncStatusToShipment(eq("SWD-8942-IN"), eq("Delivered"), eq("Customer Home"), eq(28.46), eq(77.05));
    }
}
