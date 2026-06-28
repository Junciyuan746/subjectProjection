package com.subjectprojection.library.dto;

import com.subjectprojection.library.enums.RoleType;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record UserView(
            String id,
            String username,
            RoleType role,
            Integer creditScore,
            Integer cancelCount,
            Integer totalCreditDeducted,
            Instant createdAt
    ) {}
    public record LoginResponse(String token, UserView user) {}
}
