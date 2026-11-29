package com.swiftdispatch.tracking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Smart Delivery ETA and Delay Detection Calculator Tests")
class SmartEtaCalculatorTest {

    private SmartEtaCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new SmartEtaCalculator();
    }

    @Test
    @DisplayName("Calculate geodesic road distance between Mumbai and Delhi")
    void testCalculateDistanceKm() {
        // Mumbai: 19.0760, 72.8777 | Delhi: 28.6139, 77.2090
        double dist = calculator.calculateDistanceKm(19.0760, 72.8777, 28.6139, 77.2090);
        assertThat(dist).isGreaterThan(1200.0);
        assertThat(dist).isLessThan(1900.0);
    }

    @Test
    @DisplayName("Calculate distance with null or zero coordinates returns 0.0")
    void testCalculateDistanceKm_ZeroOrNull() {
        assertThat(calculator.calculateDistanceKm(null, null, 28.6, 77.2)).isEqualTo(0.0);
        assertThat(calculator.calculateDistanceKm(0.0, 0.0, 0.0, 0.0)).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Compute dynamic ETA detects ON_TIME when delivery is well within SLA window")
    void testComputeEta_OnTime() {
        String farFutureDelivery = LocalDate.now().plusDays(5).toString();

        SmartEtaCalculator.EtaResult res = calculator.computeEta(
                19.0760, 72.8777,
                19.2183, 72.9781, // nearby Thane
                "STANDARD",
                farFutureDelivery,
                40.0
        );

        assertThat(res).isNotNull();
        assertThat(res.getDelayStatus()).isEqualTo("ON_TIME");
        assertThat(res.getDelayMinutes()).isEqualTo(0);
        assertThat(res.isDelayed()).isFalse();
        assertThat(res.getEstimatedDeliveryTime()).isNotNull();
        assertThat(res.getRemainingDistanceKm()).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("Compute dynamic ETA detects DELAYED when ETA exceeds guaranteed deadline")
    void testComputeEta_Delayed() {
        // Guaranteed deadline in the past or immediately now with long distance remaining
        String overdueDelivery = LocalDate.now().minusDays(1).toString();

        SmartEtaCalculator.EtaResult res = calculator.computeEta(
                19.0760, 72.8777, // Mumbai
                28.6139, 77.2090, // Delhi (1400+ km away)
                "STANDARD",
                overdueDelivery,
                45.0
        );

        assertThat(res).isNotNull();
        assertThat(res.getDelayStatus()).isEqualTo("DELAYED");
        assertThat(res.getDelayMinutes()).isGreaterThan(0);
        assertThat(res.isDelayed()).isTrue();
        assertThat(res.getDelayReason()).contains("Transit delay");
    }

    @Test
    @DisplayName("Compute dynamic ETA respects Priority speed tier (OVERNIGHT vs STANDARD)")
    void testComputeEta_PrioritySpeedTier() {
        String deadline = LocalDate.now().plusDays(3).toString();

        SmartEtaCalculator.EtaResult standardRes = calculator.computeEta(
                19.0760, 72.8777, 28.6139, 77.2090, "STANDARD", deadline, null
        );
        SmartEtaCalculator.EtaResult overnightRes = calculator.computeEta(
                19.0760, 72.8777, 28.6139, 77.2090, "OVERNIGHT", deadline, null
        );

        assertThat(overnightRes.getEstimatedSpeedKmph()).isGreaterThan(standardRes.getEstimatedSpeedKmph());
    }
}
