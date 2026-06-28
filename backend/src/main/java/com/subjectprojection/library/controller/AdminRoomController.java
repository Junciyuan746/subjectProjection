package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.RoomDtos;
import com.subjectprojection.library.security.AppUserPrincipal;
import com.subjectprojection.library.service.RoomService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rooms")
@PreAuthorize("hasRole('admin')")
public class AdminRoomController {
    private final RoomService roomService;

    public AdminRoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public Map<String, RoomDtos.RoomView> create(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody RoomDtos.CreateRoomRequest request
    ) {
        return Map.of("room", roomService.create(principal.getId(), request));
    }

    @PutMapping("/{id}")
    public Map<String, RoomDtos.RoomView> update(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String roomId,
            @RequestBody RoomDtos.UpdateRoomRequest request
    ) {
        return Map.of("room", roomService.update(principal.getId(), roomId, request));
    }

    @PatchMapping("/{id}/status")
    public Map<String, RoomDtos.RoomView> status(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String roomId,
            @Valid @RequestBody RoomDtos.RoomStatusRequest request
    ) {
        return Map.of("room", roomService.updateStatus(principal.getId(), roomId, request));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String roomId
    ) {
        roomService.delete(principal.getId(), roomId);
        return Map.of("message", "Room deleted.");
    }
}
