package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.BookingDtos;
import com.subjectprojection.library.security.AppUserPrincipal;
import com.subjectprojection.library.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/bookings")
@PreAuthorize("hasRole('admin')")
public class AdminBookingController {
    private final BookingService bookingService;

    public AdminBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public Map<String, List<BookingDtos.BookingView>> allBookings() {
        return Map.of("bookings", bookingService.allBookings());
    }

    @PostMapping
    public Map<String, BookingDtos.BookingView> createByAdmin(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody BookingDtos.CreateAdminBookingRequest request
    ) {
        return Map.of("booking", bookingService.createByAdmin(principal.getId(), request));
    }

    @PatchMapping("/{id}/review")
    public Map<String, BookingDtos.BookingView> review(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String bookingId,
            @Valid @RequestBody BookingDtos.ReviewBookingRequest request
    ) {
        return Map.of("booking", bookingService.review(principal.getId(), bookingId, request));
    }

    @DeleteMapping("/{id}")
    public Map<String, BookingDtos.BookingView> cancelByAdmin(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String bookingId
    ) {
        return Map.of("booking", bookingService.cancelByAdmin(principal.getId(), bookingId));
    }
}
