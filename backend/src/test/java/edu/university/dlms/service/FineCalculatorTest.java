package edu.university.dlms.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FineCalculatorTest {

    private final FineCalculator calculator = new FineCalculator();

    @Test
    void onTimeOrEarlyReturnHasZeroFine() {
        LocalDate due = LocalDate.of(2026, 10, 1);
        assertThat(calculator.calculateOverdueFine(due, due, new BigDecimal("2.00")))
                .isEqualByComparingTo("0.00");
        assertThat(calculator.calculateOverdueFine(due, due.minusDays(3), new BigDecimal("2.00")))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void oneDayLateCalculatesOneDayFine() {
        LocalDate due = LocalDate.of(2026, 10, 1);
        assertThat(calculator.calculateOverdueFine(due, LocalDate.of(2026, 10, 2), new BigDecimal("2.00")))
                .isEqualByComparingTo("2.00");
    }

    @Test
    void fiveDaysLateWithStudentPolicyCalculatesTenRupees() {
        LocalDate due = LocalDate.of(2026, 10, 1);
        assertThat(calculator.calculateOverdueFine(due, LocalDate.of(2026, 10, 6), new BigDecimal("2.00")))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void thirtyDaysLateWithConfigurableRate() {
        LocalDate due = LocalDate.of(2026, 10, 1);
        assertThat(calculator.calculateOverdueFine(due, due.plusDays(30), new BigDecimal("5.00")))
                .isEqualByComparingTo("150.00");
    }
}
