package com.swiftdispatch.tracking.repository;

import com.swiftdispatch.tracking.model.CourierTelemetry;
import com.swiftdispatch.tracking.model.TrackingCheckpoint;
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
@DisplayName("Tracking Repositories JPA Tests")
class TrackingRepositoryTest {

    @Autowired
    private TrackingCheckpointRepository checkpointRepository;

    @Autowired
    private CourierTelemetryRepository telemetryRepository;

    @Test
    @DisplayName("Save and retrieve checkpoints ordered by creation time")
    void testCheckpointPersistenceAndQuery() {
        TrackingCheckpoint cp1 = new TrackingCheckpoint();
        cp1.setId("chk-t-1");
        cp1.setTrackingId("SWD-TEST-01");
        cp1.setTitle("Booked");
        cp1.setStatus("Booked");
        cp1.setLocation("Origin Hub");
        cp1.setTimestamp("Nov 29, 2026, 01:00 AM");
        cp1.setCurrent(false);
        cp1.setCompleted(true);
        checkpointRepository.save(cp1);

        TrackingCheckpoint cp2 = new TrackingCheckpoint();
        cp2.setId("chk-t-2");
        cp2.setTrackingId("SWD-TEST-01");
        cp2.setTitle("In Transit");
        cp2.setStatus("In Transit");
        cp2.setLocation("Highway Hub");
        cp2.setTimestamp("Nov 29, 2026, 02:00 AM");
        cp2.setCurrent(true);
        cp2.setCompleted(true);
        checkpointRepository.save(cp2);

        List<TrackingCheckpoint> list = checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc("swd-test-01");
        assertThat(list).hasSize(2);
        assertThat(list.get(0).getTitle()).isEqualTo("Booked");
        assertThat(list.get(1).getTitle()).isEqualTo("In Transit");
    }

    @Test
    @DisplayName("Save and retrieve latest courier telemetry by tracking ID")
    void testTelemetryPersistenceAndQuery() {
        CourierTelemetry tel = new CourierTelemetry();
        tel.setId("tel-t-1");
        tel.setTrackingId("SWD-TEST-02");
        tel.setCourierId("CR-201");
        tel.setLat(19.076);
        tel.setLng(72.877);
        tel.setCityName("Mumbai");
        telemetryRepository.save(tel);

        Optional<CourierTelemetry> found = telemetryRepository.findTopByTrackingIdIgnoreCaseOrderByUpdatedAtDesc("swd-test-02");
        assertThat(found).isPresent();
        assertThat(found.get().getCourierId()).isEqualTo("CR-201");
        assertThat(found.get().getCityName()).isEqualTo("Mumbai");
    }
}
