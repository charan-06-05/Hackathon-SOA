package com.swiftdispatch.shipment.repository;

import com.swiftdispatch.shipment.model.Shipment;
import com.swiftdispatch.shipment.model.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, String> {

    Optional<Shipment> findByTrackingIdIgnoreCase(String trackingId);

    List<Shipment> findByCustomerId(String customerId);

    List<Shipment> findByCustomerEmailIgnoreCase(String customerEmail);

    List<Shipment> findByAssignedCourierId(String courierId);

    List<Shipment> findByStatus(ShipmentStatus status);

    List<Shipment> findByDelayStatusIn(List<String> delayStatuses);

    boolean existsByTrackingIdIgnoreCase(String trackingId);
}
