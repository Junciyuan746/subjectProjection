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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PreAuthorize("hasRole('reader')")
    @PostMapping("/bookings")
    public Map<String, BookingDtos.BookingView> createByReader(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody BookingDtos.CreateReaderBookingRequest request
    ) {
        return Map.of("booking", bookingService.createByReader(principal.getId(), request));
    }

    @PreAuthorize("hasRole('reader')")
    @GetMapping("/bookings/my")
    public Map<String, List<BookingDtos.BookingView>> myBookings(@AuthenticationPrincipal AppUserPrincipal principal) {
        return Map.of("bookings", bookingService.myBookings(principal.getId()));
    }

    @PreAuthorize("hasRole('reader')")
    @DeleteMapping("/bookings/{id}")
    public Map<String, BookingDtos.BookingView> cancelByReader(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") String bookingId
    ) {
        return Map.of("booking", bookingService.cancelByReader(principal.getId(), bookingId));
    }
}
