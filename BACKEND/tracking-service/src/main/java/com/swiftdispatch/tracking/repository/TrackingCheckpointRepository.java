package com.swiftdispatch.tracking.repository;

import com.swiftdispatch.tracking.model.TrackingCheckpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingCheckpointRepository extends JpaRepository<TrackingCheckpoint, String> {

    List<TrackingCheckpoint> findByTrackingIdIgnoreCaseOrderByCreatedAtAsc(String trackingId);

    void deleteByTrackingIdIgnoreCase(String trackingId);

    long countByTrackingIdIgnoreCase(String trackingId);
}
