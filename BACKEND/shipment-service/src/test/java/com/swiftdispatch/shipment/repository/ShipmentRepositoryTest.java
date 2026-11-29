package com.swiftdispatch.shipment.repository;

import com.swiftdispatch.shipment.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ShipmentRepository JPA Repository Tests")
class ShipmentRepositoryTest {

    @Autowired
    private ShipmentRepository shipmentRepository;

    private Shipment createTestShipment(String id, String trackingId, String customerId, String courierId, ShipmentStatus status) {
        Shipment s = new Shipment();
        s.setId(id);
        s.setTrackingId(trackingId);
        s.setCustomerId(customerId);
        s.setCustomerEmail(customerId.toLowerCase() + "@example.com");
        s.setCustomerName("Customer " + customerId);
        s.setAssignedCourierId(courierId);
        s.setStatus(status);
        s.setSender(new SenderInfo("Sender", "+91-9876543210", "Addr 1", "Mumbai", "MH", "400001", 19.0, 72.8));
        s.setReceiver(new ReceiverInfo("Receiver", "+91-9811223344", "Addr 2", "Delhi", "DL", "110001", 28.6, 77.2));
        s.setPackageInfo(new PackageInfo(PackageType.PARCEL, "Documents", 1.5, DeliveryPriority.EXPRESS, ""));
        s.setBookingDate("2026-11-29");
        s.setExpectedDelivery("2026-12-02");
        s.setPrice(250.0);
        return s;
    }

    @Test
    @DisplayName("Find shipment by tracking ID case-insensitively")
    void testFindByTrackingIdIgnoreCase() {
        Shipment s = createTestShipment("shp-repo-1", "SWD-9991-IN", "CUST-1001", "CR-201", ShipmentStatus.PENDING);
        shipmentRepository.save(s);

        Optional<Shipment> found = shipmentRepository.findByTrackingIdIgnoreCase("swd-9991-in");
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo("shp-repo-1");
    }

    @Test
    @DisplayName("Find shipments by customer ID")
    void testFindByCustomerId() {
        Shipment s1 = createTestShipment("shp-repo-2", "SWD-9992-IN", "CUST-2002", null, ShipmentStatus.PENDING);
        Shipment s2 = createTestShipment("shp-repo-3", "SWD-9993-IN", "CUST-2002", "CR-201", ShipmentStatus.IN_TRANSIT);
        shipmentRepository.saveAll(List.of(s1, s2));

        List<Shipment> list = shipmentRepository.findByCustomerId("CUST-2002");
        assertThat(list).hasSize(2);
    }

    @Test
    @DisplayName("Find shipments by assigned courier ID")
    void testFindByAssignedCourierId() {
        Shipment s = createTestShipment("shp-repo-4", "SWD-9994-IN", "CUST-3003", "CR-555", ShipmentStatus.IN_TRANSIT);
        shipmentRepository.save(s);

        List<Shipment> list = shipmentRepository.findByAssignedCourierId("CR-555");
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getTrackingId()).isEqualTo("SWD-9994-IN");
    }

    @Test
    @DisplayName("Find shipments by shipment status")
    void testFindByStatus() {
        Shipment s = createTestShipment("shp-repo-5", "SWD-9995-IN", "CUST-4004", null, ShipmentStatus.DELIVERED);
        shipmentRepository.save(s);

        List<Shipment> delivered = shipmentRepository.findByStatus(ShipmentStatus.DELIVERED);
        assertThat(delivered).isNotEmpty();
    }
}
