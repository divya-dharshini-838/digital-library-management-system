package edu.university.dlms.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class FineCalculator {

    public BigDecimal calculateOverdueFine(LocalDate dueDate, LocalDate returnDate, BigDecimal finePerDay) {
        if (dueDate == null || returnDate == null || finePerDay == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        if (overdueDays <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return finePerDay.multiply(BigDecimal.valueOf(overdueDays)).setScale(2, RoundingMode.HALF_UP);
    }

    public long calculateDaysOverdue(LocalDate dueDate, LocalDate referenceDate) {
        if (dueDate == null || referenceDate == null) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, referenceDate));
    }
}
