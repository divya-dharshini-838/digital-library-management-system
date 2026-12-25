package edu.university.dlms.dto;

import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.Role;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class MemberDtos {
    private MemberDtos() {}

    public record MemberDto(
            Long id,
            String collegeId,
            String name,
            String email,
            Role role,
            MemberType memberType,
            String department,
            boolean active,
            Instant createdAt
    ) {}

    public record CreateLibrarianRequest(
            @NotBlank(message = "Employee ID is required") String collegeId,
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Valid email required") String email,
            @NotBlank(message = "Department is required") String department,
            @NotBlank(message = "Password is required") @Size(min = 6, message = "Password must be at least 6 characters") String password
    ) {}

    public record UpdateMemberStatusRequest(
            boolean active
    ) {}

    public record LoanPolicyDto(
            MemberType memberType,
            int loanDays,
            int maxBooks,
            BigDecimal finePerDay,
            int maxRenewals
    ) {}

    public record UpdateLoanPolicyRequest(
            @Min(value = 1, message = "Loan days must be at least 1") int loanDays,
            @Min(value = 1, message = "Max books must be at least 1") int maxBooks,
            @DecimalMin(value = "0.00", message = "Fine per day cannot be negative") @NotNull BigDecimal finePerDay,
            @Min(value = 0, message = "Max renewals cannot be negative") int maxRenewals
    ) {}
}
