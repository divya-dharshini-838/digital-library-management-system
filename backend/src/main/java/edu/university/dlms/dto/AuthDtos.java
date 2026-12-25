package edu.university.dlms.dto;

import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "College ID is required") String collegeId,
            @NotBlank(message = "Full name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Department is required") String department,
            @NotNull(message = "Member type is required") MemberType memberType,
            @NotBlank(message = "Password is required") @Size(min = 6, message = "Password must be at least 6 characters") String password
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record UserProfileDto(
            Long id,
            String collegeId,
            String name,
            String email,
            Role role,
            MemberType memberType,
            String department,
            boolean active
    ) {}

    public record AuthResponse(
            String token,
            UserProfileDto user
    ) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "Current password is required") String currentPassword,
            @NotBlank(message = "New password is required") @Size(min = 6, message = "New password must be at least 6 characters") String newPassword
    ) {}
}
