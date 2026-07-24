package com.smartparking.strategy;

import com.smartparking.strategy.fee.BusFeeStrategy;
import com.smartparking.strategy.fee.CarFeeStrategy;
import com.smartparking.strategy.fee.MotorcycleFeeStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Fee calculation strategy tests")
class FeeCalculationTest {

    // ─── Car (₹40/hr) ──────────────────────────────────────────────

    @Test
    @DisplayName("Car: exactly 1 hour → ₹40.00")
    void car_exactly1Hour() {
        CarFeeStrategy strategy = carStrategy();
        assertThat(strategy.calculateFee(60)).isEqualByComparingTo("40.00");
    }

    @Test
    @DisplayName("Car: 30 minutes (< 1 hr) → charged 1 hour → ₹40.00")
    void car_lessThan1Hour_charged1Hour() {
        CarFeeStrategy strategy = carStrategy();
        assertThat(strategy.calculateFee(30)).isEqualByComparingTo("40.00");
    }

    @Test
    @DisplayName("Car: 61 minutes (partial second hour) → charged 2 hours → ₹80.00")
    void car_61Minutes_charged2Hours() {
        CarFeeStrategy strategy = carStrategy();
        assertThat(strategy.calculateFee(61)).isEqualByComparingTo("80.00");
    }

    @Test
    @DisplayName("Car: 150 minutes (2h30m) → ceiling → 3 hours → ₹120.00")
    void car_150Minutes_charged3Hours() {
        CarFeeStrategy strategy = carStrategy();
        assertThat(strategy.calculateFee(150)).isEqualByComparingTo("120.00");
    }

    // ─── Motorcycle (₹20/hr) ───────────────────────────────────────

    @Test
    @DisplayName("Motorcycle: 1 minute → minimum 1 hour → ₹20.00")
    void motorcycle_minimum1Hour() {
        MotorcycleFeeStrategy strategy = motorcycleStrategy();
        assertThat(strategy.calculateFee(1)).isEqualByComparingTo("20.00");
    }

    @Test
    @DisplayName("Motorcycle: 120 minutes (2 hrs exact) → ₹40.00")
    void motorcycle_120Minutes() {
        MotorcycleFeeStrategy strategy = motorcycleStrategy();
        assertThat(strategy.calculateFee(120)).isEqualByComparingTo("40.00");
    }

    // ─── Bus (₹80/hr) ──────────────────────────────────────────────

    @Test
    @DisplayName("Bus: exactly 3 hours → ₹240.00")
    void bus_3Hours() {
        BusFeeStrategy strategy = busStrategy();
        assertThat(strategy.calculateFee(180))
                .isEqualByComparingTo("240.00");
    }

    @Test
    @DisplayName("Bus: 181 minutes → ceiling → 4 hours → ₹320.00")
    void bus_181Minutes_charged4Hours() {
        BusFeeStrategy strategy = busStrategy();
        assertThat(strategy.calculateFee(181))
                .isEqualByComparingTo("320.00");
    }

    // ─── Parameterized scenarios ──────────────────────────────────

    @ParameterizedTest(name = "Car {0} minutes → ₹{1}")
    @CsvSource({
            "0,40.00",
            "1,40.00",
            "59,40.00",
            "60,40.00",
            "61,80.00",
            "120,80.00",
            "121,120.00",
            "180,120.00",
            "240,160.00"
    })
    void car_parameterized(long minutes, String expectedFee) {
        assertThat(carStrategy().calculateFee(minutes))
                .isEqualByComparingTo(new BigDecimal(expectedFee));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private CarFeeStrategy carStrategy() {
        CarFeeStrategy s = new CarFeeStrategy();
        ReflectionTestUtils.setField(s, "hourlyRate", new BigDecimal("40.00"));
        ReflectionTestUtils.setField(s, "minimumHours", 1);
        return s;
    }

    private MotorcycleFeeStrategy motorcycleStrategy() {
        MotorcycleFeeStrategy s = new MotorcycleFeeStrategy();
        ReflectionTestUtils.setField(s, "hourlyRate", new BigDecimal("20.00"));
        ReflectionTestUtils.setField(s, "minimumHours", 1);
        return s;
    }

    private BusFeeStrategy busStrategy() {
        BusFeeStrategy s = new BusFeeStrategy();
        ReflectionTestUtils.setField(s, "hourlyRate", new BigDecimal("80.00"));
        ReflectionTestUtils.setField(s, "minimumHours", 1);
        return s;
    }
}
