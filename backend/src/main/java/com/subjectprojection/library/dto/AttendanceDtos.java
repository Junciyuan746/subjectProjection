package com.subjectprojection.library.dto;

import com.subjectprojection.library.enums.AttendanceStatus;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class AttendanceDtos {
    private AttendanceDtos() {}

    public record AttendanceActionRequest(
            @NotBlank String bookingId,
            Instant simulatedAt
    ) {}

    public record AttendanceView(
            String id,
            String bookingId,
            String userId,
            String roomId,
            Instant checkInAt,
            Instant checkOutAt,
            AttendanceStatus status,
            Integer creditDelta,
            String note,
            String simulatedByAdminId,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record AttendanceSessionView(
            BookingDtos.BookingView booking,
            AttendanceView attendance
    ) {}
}
