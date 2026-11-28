package com.swiftdispatch.tracking.repository;

import com.swiftdispatch.tracking.model.CourierTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourierTelemetryRepository extends JpaRepository<CourierTelemetry, String> {

    Optional<CourierTelemetry> findTopByTrackingIdIgnoreCaseOrderByUpdatedAtDesc(String trackingId);

    Optional<CourierTelemetry> findTopByCourierIdOrderByUpdatedAtDesc(String courierId);

    List<CourierTelemetry> findByTrackingIdIgnoreCaseOrderByUpdatedAtDesc(String trackingId);
}
