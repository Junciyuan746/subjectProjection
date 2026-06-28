package com.subjectprojection.library.dto;

import com.subjectprojection.library.enums.RoomStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Set;

public final class RoomDtos {
    private RoomDtos() {}

    public record RoomView(
            String id,
            String name,
            String location,
            Integer capacity,
            Set<String> equipment,
            RoomStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record CreateRoomRequest(
            @NotBlank String name,
            @NotBlank String location,
            @NotNull Integer capacity,
            Set<String> equipment,
            RoomStatus status
    ) {}

    public record UpdateRoomRequest(String name, String location, Integer capacity, Set<String> equipment) {}
    public record RoomStatusRequest(@NotNull RoomStatus status) {}
}
