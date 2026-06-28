package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.AttendanceDtos;
import com.subjectprojection.library.security.AppUserPrincipal;
import com.subjectprojection.library.service.AttendanceService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
@PreAuthorize("hasRole('reader')")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/sessions")
    public Map<String, List<AttendanceDtos.AttendanceSessionView>> listSessions(
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        return Map.of("sessions", attendanceService.listSessionsForReader(principal.getId()));
    }

    @PostMapping("/check-in")
    public Map<String, AttendanceDtos.AttendanceSessionView> checkIn(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody AttendanceDtos.AttendanceActionRequest request
    ) {
        return Map.of("session", attendanceService.checkIn(principal.getId(), request));
    }

    @PostMapping("/check-out")
    public Map<String, AttendanceDtos.AttendanceSessionView> checkOut(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody AttendanceDtos.AttendanceActionRequest request
    ) {
        return Map.of("session", attendanceService.checkOut(principal.getId(), request));
    }

    @PostMapping("/simulate-missed")
    public Map<String, AttendanceDtos.AttendanceSessionView> simulateMissedCheckIn(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody AttendanceDtos.AttendanceActionRequest request
    ) {
        return Map.of("session", attendanceService.simulateMissedCheckIn(principal.getId(), request));
    }
}
