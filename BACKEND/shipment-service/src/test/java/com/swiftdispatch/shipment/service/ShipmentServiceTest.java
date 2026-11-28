package com.swiftdispatch.shipment.service;

import com.swiftdispatch.shipment.client.NotificationClient;
import com.swiftdispatch.shipment.client.TrackingClient;
import com.swiftdispatch.shipment.dto.*;
import com.swiftdispatch.shipment.model.*;
import com.swiftdispatch.shipment.repository.ShipmentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private TrackingClient trackingClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private ShipmentService shipmentService;

    private Shipment sampleShipment;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        sampleShipment = new Shipment();
        sampleShipment.setId("shp-1001");
        sampleShipment.setTrackingId("SWD-8942-IN");
        sampleShipment.setCustomerId("CUST-1001");
        sampleShipment.setCustomerName("Rajesh Sharma");
        sampleShipment.setStatus(ShipmentStatus.PENDING);
        sampleShipment.setSender(new SenderInfo("Rajesh", "+91-9876543210", "Address 1", "Mumbai", "MH", "400001", 19.0, 72.8));
        sampleShipment.setReceiver(new ReceiverInfo("Amit", "+91-9811223344", "Address 2", "Delhi", "DL", "110001", 28.6, 77.2));
        sampleShipment.setPackageInfo(new PackageInfo(PackageType.PARCEL, "Books", 2.0, DeliveryPriority.STANDARD, ""));
        sampleShipment.setPrice(310.0);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    void testCreateShipment_Success() {
        CreateShipmentRequest req = new CreateShipmentRequest();
        req.setCustomerId("CUST-1001");
        req.setCustomerName("Rajesh Sharma");
        req.setSender(sampleShipment.getSender());
        req.setReceiver(sampleShipment.getReceiver());
        req.setPackageInfo(sampleShipment.getPackageInfo());

        when(shipmentRepository.existsByTrackingIdIgnoreCase(anyString())).thenReturn(false);
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        ShipmentResponse res = shipmentService.createShipment(req, "rajesh@example.com");

        assertNotNull(res);
        assertNotNull(res.getTrackingId());
        assertTrue(res.getTrackingId().startsWith("SWD-"));
        assertEquals("Pending", res.getStatus());
        verify(shipmentRepository).save(any(Shipment.class));
        verify(trackingClient).initializeTracking(anyString(), anyString(), anyDouble(), anyDouble());
    }

    @Test
    void testGetShipment_Success() {
        when(shipmentRepository.findById("SWD-8942-IN")).thenReturn(Optional.empty());
        when(shipmentRepository.findByTrackingIdIgnoreCase("SWD-8942-IN")).thenReturn(Optional.of(sampleShipment));

        ShipmentResponse res = shipmentService.getShipment("SWD-8942-IN");

        assertNotNull(res);
        assertEquals("SWD-8942-IN", res.getTrackingId());
    }

    @Test
    void testAssignCourier_Success() {
        when(shipmentRepository.findById("shp-1001")).thenReturn(Optional.of(sampleShipment));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        AssignCourierRequest req = new AssignCourierRequest();
        req.setCourierId("CR-201");
        req.setCourierName("Suresh Kumar");
        req.setCourierPhone("+91-9900112233");

        ShipmentResponse res = shipmentService.assignCourier("shp-1001", req);

        assertNotNull(res);
        assertEquals("CR-201", res.getAssignedCourierId());
        assertEquals("Picked Up", res.getStatus());
        verify(notificationClient).sendNotification(anyString(), anyString(), eq("assignment"), eq("courier"), eq("SWD-8942-IN"), eq("CR-201"));
    }

    @Test
    void testUpdateStatus_Success() {
        when(shipmentRepository.findById("shp-1001")).thenReturn(Optional.of(sampleShipment));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        UpdateShipmentStatusRequest req = new UpdateShipmentStatusRequest();
        req.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
        req.setLocation("Mumbai Delivery Hub");

        ShipmentResponse res = shipmentService.updateStatus("shp-1001", req);

        assertNotNull(res);
        assertEquals("Out for Delivery", res.getStatus());
        verify(trackingClient).updateStatusCheckpoint(eq("SWD-8942-IN"), eq("Out for Delivery"), eq("Mumbai Delivery Hub"), anyString(), any(), any());
    }

    @Test
    void testCancelShipment_Success() {
        when(shipmentRepository.findById("shp-1001")).thenReturn(Optional.of(sampleShipment));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        ShipmentResponse res = shipmentService.cancelShipment("shp-1001");

        assertNotNull(res);
        assertEquals("Cancelled", res.getStatus());
        verify(notificationClient).sendNotification(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testDeleteShipment_Success() {
        when(shipmentRepository.existsById("shp-1001")).thenReturn(true);
        doNothing().when(shipmentRepository).deleteById("shp-1001");

        assertDoesNotThrow(() -> shipmentService.deleteShipment("shp-1001"));
        verify(shipmentRepository).deleteById("shp-1001");
    }

    @Test
    void testDeleteShipment_NotFound() {
        when(shipmentRepository.existsById("NON-EXISTENT")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> shipmentService.deleteShipment("NON-EXISTENT"));
    }

    @Test
    void testGetShipment_NotFound_ThrowsException() {
        when(shipmentRepository.findById("NON-EXISTENT")).thenReturn(Optional.empty());
        when(shipmentRepository.findByTrackingIdIgnoreCase("NON-EXISTENT")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> shipmentService.getShipment("NON-EXISTENT"));
    }
}
