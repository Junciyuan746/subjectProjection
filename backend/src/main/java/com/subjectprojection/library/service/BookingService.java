package com.subjectprojection.library.service;

import com.subjectprojection.library.common.AuditActions;
import com.subjectprojection.library.common.IdGenerator;
import com.subjectprojection.library.dto.BookingDtos;
import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.entity.Booking;
import com.subjectprojection.library.entity.Room;
import com.subjectprojection.library.enums.BookingStatus;
import com.subjectprojection.library.enums.RoleType;
import com.subjectprojection.library.enums.RoomStatus;
import com.subjectprojection.library.exception.ApiException;
import com.subjectprojection.library.mapper.ViewMapper;
import com.subjectprojection.library.repository.BookingRepository;
import com.subjectprojection.library.repository.RoomRepository;
import com.subjectprojection.library.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class BookingService {
    private static final int CANCEL_CREDIT_DEDUCTION = 10;
    private static final int MIN_CREDIT_TO_CREATE_BOOKING = 60;

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ViewMapper viewMapper;
    private final AuditService auditService;

    public BookingService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            ViewMapper viewMapper,
            AuditService auditService
    ) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.viewMapper = viewMapper;
        this.auditService = auditService;
    }

    public BookingDtos.BookingView createByReader(String readerId, BookingDtos.CreateReaderBookingRequest request) {
        validateTimeRange(request.startTime(), request.endTime());
        AppUser reader = userRepository.findById(readerId).orElseThrow(() -> new ApiException(404, "Reader not found."));
        ensureReaderCanCreateBooking(reader);
        Room room = roomRepository.findById(request.roomId()).orElseThrow(() -> new ApiException(404, "Room not found."));
        if (room.getStatus() == RoomStatus.maintenance) throw new ApiException(409, "Room is under maintenance.");
        ensureNoOverlap(request.roomId(), request.startTime(), request.endTime(), null, Set.of(BookingStatus.pending, BookingStatus.approved));

        Booking booking = new Booking();
        booking.setId(IdGenerator.create("booking"));
        booking.setRoomId(request.roomId());
        booking.setUserId(readerId);
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setPurpose(request.purpose() == null ? "" : request.purpose());
        booking.setStatus(BookingStatus.pending);
        booking.setCreatedAt(Instant.now());
        booking.setUpdatedAt(Instant.now());
        bookingRepository.save(booking);
        return viewMapper.toBooking(booking, room, null);
    }

    public List<BookingDtos.BookingView> myBookings(String readerId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(readerId).stream().map(booking -> {
            Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
            return viewMapper.toBooking(booking, room, null);
        }).toList();
    }

    public BookingDtos.BookingView cancelByReader(String readerId, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ApiException(404, "Booking not found or cannot be cancelled."));
        if (!booking.getUserId().equals(readerId) || (booking.getStatus() != BookingStatus.pending && booking.getStatus() != BookingStatus.approved)) {
            throw new ApiException(404, "Booking not found or cannot be cancelled.");
        }
        AppUser reader = userRepository.findById(readerId).orElseThrow(() -> new ApiException(404, "Reader not found."));
        booking.setStatus(BookingStatus.cancelled);
        booking.setUpdatedAt(Instant.now());
        bookingRepository.save(booking);
        applyCreditPenalty(reader);
        userRepository.save(reader);
        Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
        return viewMapper.toBooking(booking, room, reader);
    }

    public List<BookingDtos.BookingView> allBookings() {
        return bookingRepository.findAll().stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).map(booking -> {
            Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
            AppUser user = userRepository.findById(booking.getUserId()).orElse(null);
            return viewMapper.toBooking(booking, room, user);
        }).toList();
    }

    public BookingDtos.BookingView createByAdmin(String adminUserId, BookingDtos.CreateAdminBookingRequest request) {
        validateTimeRange(request.startTime(), request.endTime());
        Room room = roomRepository.findById(request.roomId()).orElseThrow(() -> new ApiException(404, "Room not found."));
        if (room.getStatus() == RoomStatus.maintenance) throw new ApiException(409, "Room is under maintenance.");
        AppUser reader = userRepository.findById(request.userId()).orElseThrow(() -> new ApiException(400, "userId must belong to a reader."));
        if (reader.getRole() != RoleType.reader) throw new ApiException(400, "userId must belong to a reader.");
        ensureReaderCanCreateBooking(reader);
        ensureNoOverlap(request.roomId(), request.startTime(), request.endTime(), null, Set.of(BookingStatus.pending, BookingStatus.approved));

        Booking booking = new Booking();
        booking.setId(IdGenerator.create("booking"));
        booking.setRoomId(request.roomId());
        booking.setUserId(request.userId());
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setPurpose(request.purpose() == null ? "" : request.purpose());
        booking.setStatus(BookingStatus.approved);
        booking.setCreatedByAdminId(adminUserId);
        booking.setCreatedAt(Instant.now());
        booking.setUpdatedAt(Instant.now());
        bookingRepository.save(booking);
        auditService.log(adminUserId, AuditActions.BOOKING_CREATED_BY_ADMIN, "booking", booking.getId(), Map.of("readerId", request.userId()));
        return viewMapper.toBooking(booking, room, reader);
    }

    public BookingDtos.BookingView review(String adminUserId, String bookingId, BookingDtos.ReviewBookingRequest request) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ApiException(404, "Booking not found."));
        if (booking.getStatus() != BookingStatus.pending) throw new ApiException(409, "Only pending bookings can be reviewed.");

        if ("approve".equals(request.decision())) {
            ensureNoOverlap(booking.getRoomId(), booking.getStartTime(), booking.getEndTime(), booking.getId(), Set.of(BookingStatus.approved));
            booking.setStatus(BookingStatus.approved);
            booking.setRejectReason(null);
            auditService.log(adminUserId, AuditActions.BOOKING_APPROVED, "booking", bookingId, Map.of());
        } else if ("reject".equals(request.decision())) {
            booking.setStatus(BookingStatus.rejected);
            booking.setRejectReason(request.rejectReason() == null || request.rejectReason().isBlank() ? "Rejected by admin." : request.rejectReason());
            auditService.log(adminUserId, AuditActions.BOOKING_REJECTED, "booking", bookingId, Map.of("rejectReason", booking.getRejectReason()));
        } else {
            throw new ApiException(400, "decision must be approve or reject.");
        }
        booking.setUpdatedAt(Instant.now());
        bookingRepository.save(booking);
        Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
        AppUser user = userRepository.findById(booking.getUserId()).orElse(null);
        return viewMapper.toBooking(booking, room, user);
    }

    public BookingDtos.BookingView cancelByAdmin(String adminUserId, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ApiException(404, "Booking not found or already inactive."));
        if (booking.getStatus() == BookingStatus.cancelled || booking.getStatus() == BookingStatus.rejected) {
            throw new ApiException(404, "Booking not found or already inactive.");
        }
        booking.setStatus(BookingStatus.cancelled);
        booking.setUpdatedAt(Instant.now());
        bookingRepository.save(booking);
        auditService.log(adminUserId, AuditActions.BOOKING_CANCELLED_BY_ADMIN, "booking", bookingId, Map.of());
        Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
        AppUser user = userRepository.findById(booking.getUserId()).orElse(null);
        return viewMapper.toBooking(booking, room, user);
    }

    private void ensureNoOverlap(String roomId, Instant start, Instant end, String ignoredId, Set<BookingStatus> statuses) {
        boolean overlap = bookingRepository.hasOverlap(roomId, start, end, statuses, ignoredId);
        if (overlap) throw new ApiException(409, "Time conflict with an existing booking.");
    }

    private void validateTimeRange(Instant start, Instant end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new ApiException(400, "startTime must be earlier than endTime.");
        }
    }

    private void ensureReaderCanCreateBooking(AppUser reader) {
        int currentCredit = safeCredit(reader.getCreditScore());
        if (currentCredit <= MIN_CREDIT_TO_CREATE_BOOKING) {
            throw new ApiException(409, "Credit score is too low to create a new booking. Please contact admin.");
        }
    }

    private void applyCreditPenalty(AppUser reader) {
        int currentCredit = safeCredit(reader.getCreditScore());
        int currentCancelCount = safeCount(reader.getCancelCount());
        int currentDeducted = safeCount(reader.getTotalCreditDeducted());
        reader.setCreditScore(Math.max(0, currentCredit - CANCEL_CREDIT_DEDUCTION));
        reader.setCancelCount(currentCancelCount + 1);
        reader.setTotalCreditDeducted(currentDeducted + CANCEL_CREDIT_DEDUCTION);
    }

    private int safeCredit(Integer score) {
        return score == null ? AppUser.INITIAL_CREDIT_SCORE : score;
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }
}
