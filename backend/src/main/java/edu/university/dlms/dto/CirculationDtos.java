package edu.university.dlms.dto;

import edu.university.dlms.domain.enums.LoanStatus;
import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.ReservationStatus;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class CirculationDtos {
    private CirculationDtos() {}

    public record IssueRequest(
            @NotBlank(message = "Accession number is required") String accessionNo,
            @NotBlank(message = "College ID is required") String collegeId
    ) {}

    public record FineDto(
            Long id,
            Long loanId,
            String accessionNo,
            String bookTitle,
            String memberName,
            String collegeId,
            BigDecimal amount,
            String reason,
            boolean paid,
            String receiptNo,
            Instant paidAt
    ) {}

    public record PayFineRequest(
            @NotBlank(message = "Receipt number is required") String receiptNo
    ) {}

    public record LoanDto(
            Long id,
            Long memberId,
            String collegeId,
            String memberName,
            MemberType memberType,
            Long copyId,
            String accessionNo,
            Long bookId,
            String bookTitle,
            String isbn,
            LocalDate issueDate,
            LocalDate dueDate,
            LocalDate returnDate,
            int renewCount,
            LoanStatus status,
            boolean overdue,
            long daysOverdue,
            FineDto fine
    ) {}

    public record ReservationDto(
            Long id,
            Long memberId,
            String collegeId,
            String memberName,
            Long bookId,
            String bookTitle,
            String isbn,
            Instant reservedAt,
            ReservationStatus status,
            LocalDate holdUntil
    ) {}

    public record OverdueReportDto(
            Long loanId,
            String collegeId,
            String memberName,
            String department,
            String bookTitle,
            String accessionNo,
            LocalDate dueDate,
            long daysOverdue,
            BigDecimal estimatedFine
    ) {}

    public record NoDuesDto(
            String collegeId,
            String memberName,
            String department,
            MemberType memberType,
            long activeLoans,
            long unpaidFineCount,
            BigDecimal unpaidFineTotal,
            boolean cleared,
            Instant checkedAt
    ) {}

    public record MostBorrowedDto(
            Long bookId,
            String title,
            String isbn,
            long borrowCount
    ) {}

    public record DashboardAnalyticsDto(
            long totalBooks,
            long totalCopies,
            long availableCopies,
            long onLoanCopies,
            long reservedCopies,
            long activeLoans,
            long overdueLoans,
            long activeReservations,
            long totalMembers,
            long pendingApprovals,
            BigDecimal unpaidFinesTotal,
            BigDecimal collectedFinesTotal,
            Map<String, Long> booksByCategory,
            Map<String, Long> copiesByStatus,
            List<MostBorrowedDto> topBorrowedBooks
    ) {}
}
