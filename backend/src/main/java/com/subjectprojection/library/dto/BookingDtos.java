package com.subjectprojection.library.dto;

import com.subjectprojection.library.enums.BookingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public final class BookingDtos {
    private BookingDtos() {}

    public record CreateReaderBookingRequest(
            @NotBlank String roomId,
            @NotNull Instant startTime,
            @NotNull Instant endTime,
            String purpose
    ) {}

    public record CreateAdminBookingRequest(
            @NotBlank String userId,
            @NotBlank String roomId,
            @NotNull Instant startTime,
            @NotNull Instant endTime,
            String purpose
    ) {}

    public record ReviewBookingRequest(@NotBlank String decision, String rejectReason) {}

    public record BookingView(
            String id,
            String roomId,
            String userId,
            Instant startTime,
            Instant endTime,
            String purpose,
            BookingStatus status,
            String rejectReason,
            String createdByAdminId,
            Instant createdAt,
            Instant updatedAt,
            RoomDtos.RoomView room,
            AuthDtos.UserView user
    ) {}
}
