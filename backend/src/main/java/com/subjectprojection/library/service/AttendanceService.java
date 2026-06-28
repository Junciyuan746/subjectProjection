package com.subjectprojection.library.service;

import com.subjectprojection.library.common.AuditActions;
import com.subjectprojection.library.common.IdGenerator;
import com.subjectprojection.library.dto.AttendanceDtos;
import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.entity.AttendanceRecord;
import com.subjectprojection.library.entity.Booking;
import com.subjectprojection.library.entity.Room;
import com.subjectprojection.library.enums.AttendanceStatus;
import com.subjectprojection.library.enums.BookingStatus;
import com.subjectprojection.library.exception.ApiException;
import com.subjectprojection.library.mapper.ViewMapper;
import com.subjectprojection.library.repository.AttendanceRecordRepository;
import com.subjectprojection.library.repository.BookingRepository;
import com.subjectprojection.library.repository.RoomRepository;
import com.subjectprojection.library.repository.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {
    private static final int MISSED_CHECK_IN_PENALTY = 10;
    private static final Duration MISSED_CHECK_IN_WINDOW = Duration.ofMinutes(30);

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ViewMapper viewMapper;
    private final AuditService auditService;

    public AttendanceService(
            AttendanceRecordRepository attendanceRecordRepository,
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            ViewMapper viewMapper,
            AuditService auditService
    ) {
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.viewMapper = viewMapper;
        this.auditService = auditService;
    }

    public List<AttendanceDtos.AttendanceSessionView> listSessionsForReader(String readerId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(readerId).stream()
                .filter(booking -> booking.getStatus() == BookingStatus.approved)
                .peek(booking -> applyMissedCheckInPenaltyIfNeeded(booking, Instant.now()))
                .sorted(Comparator.comparing(Booking::getStartTime).reversed())
                .map(this::toSessionView)
                .toList();
    }

    public AttendanceDtos.AttendanceSessionView simulateMissedCheckIn(String readerId, AttendanceDtos.AttendanceActionRequest request) {
        Booking booking = requireOwnedApprovedBooking(readerId, request.bookingId());
        Instant referenceTime = request.simulatedAt() == null ? Instant.now() : request.simulatedAt();
        Instant checkInDeadline = booking.getStartTime().plus(MISSED_CHECK_IN_WINDOW);
        if (!referenceTime.isAfter(checkInDeadline)) {
            throw new ApiException(409, "模拟时间仍在签到时限内，不会触发超时未签到扣分。");
        }
        if (attendanceRecordRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new ApiException(409, "This booking already has an attendance record.");
        }

        applyMissedCheckInPenaltyIfNeeded(booking, referenceTime);
        return toSessionView(booking);
    }

    public AttendanceDtos.AttendanceSessionView checkIn(String readerId, AttendanceDtos.AttendanceActionRequest request) {
        Booking booking = requireOwnedApprovedBooking(readerId, request.bookingId());
        Instant actionAt = request.simulatedAt() == null ? Instant.now() : request.simulatedAt();
        Instant checkInDeadline = booking.getStartTime().plus(MISSED_CHECK_IN_WINDOW);

        if (request.simulatedAt() == null) {
            applyMissedCheckInPenaltyIfNeeded(booking, Instant.now());
        } else if (actionAt.isAfter(checkInDeadline)) {
            applyMissedCheckInPenaltyIfNeeded(booking, actionAt);
        }

        if (attendanceRecordRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new ApiException(409, "This booking already has an attendance record.");
        }

        if (actionAt.isAfter(checkInDeadline)) {
            throw new ApiException(409, "已超过签到时限（开始后30分钟内须签到），无法签到。");
        }

        String note = actionAt.isAfter(booking.getStartTime()) ? "迟到签到，信用不变" : "签到成功，信用不变";

        AttendanceRecord record = createRecord(booking, readerId);
        record.setCheckInAt(actionAt);
        record.setStatus(AttendanceStatus.checked_in);
        record.setCreditDelta(0);
        record.setNote(note);
        attendanceRecordRepository.save(record);

        auditService.log(
                readerId,
                AuditActions.ATTENDANCE_CHECK_IN,
                "attendance",
                record.getId(),
                Map.of("bookingId", booking.getId(), "creditDelta", 0, "note", note)
        );
        return toSessionView(booking);
    }

    public AttendanceDtos.AttendanceSessionView checkOut(String readerId, AttendanceDtos.AttendanceActionRequest request) {
        Booking booking = requireOwnedApprovedBooking(readerId, request.bookingId());
        AttendanceRecord record = attendanceRecordRepository.findByBookingId(booking.getId())
                .orElseThrow(() -> new ApiException(404, "No check-in record found for this booking."));
        if (record.getStatus() != AttendanceStatus.checked_in) {
            throw new ApiException(409, "Only checked-in sessions can be checked out.");
        }

        Instant actionAt = request.simulatedAt() == null ? Instant.now() : request.simulatedAt();
        if (actionAt.isBefore(record.getCheckInAt())) {
            throw new ApiException(400, "Check-out time cannot be earlier than check-in time.");
        }

        String note = record.getNote() + "；正常签退";

        record.setCheckOutAt(actionAt);
        record.setStatus(AttendanceStatus.checked_out);
        record.setNote(note);
        record.setUpdatedAt(Instant.now());
        attendanceRecordRepository.save(record);

        auditService.log(
                readerId,
                AuditActions.ATTENDANCE_CHECK_OUT,
                "attendance",
                record.getId(),
                Map.of("bookingId", booking.getId(), "creditDelta", 0, "note", note)
        );
        return toSessionView(booking);
    }

    private void applyMissedCheckInPenaltyIfNeeded(Booking booking, Instant referenceTime) {
        if (attendanceRecordRepository.findByBookingId(booking.getId()).isPresent()) {
            return;
        }
        Instant deadline = booking.getStartTime().plus(MISSED_CHECK_IN_WINDOW);
        if (!referenceTime.isAfter(deadline)) {
            return;
        }

        AttendanceRecord record = createRecord(booking, booking.getUserId());
        record.setStatus(AttendanceStatus.no_show);
        record.setCreditDelta(-MISSED_CHECK_IN_PENALTY);
        record.setNote("开始后30分钟内未签到，信用 -" + MISSED_CHECK_IN_PENALTY);
        attendanceRecordRepository.save(record);

        applyCreditChange(booking.getUserId(), -MISSED_CHECK_IN_PENALTY);

        auditService.log(
                booking.getUserId(),
                AuditActions.ATTENDANCE_NO_SHOW,
                "attendance",
                record.getId(),
                Map.of("bookingId", booking.getId(), "creditDelta", -MISSED_CHECK_IN_PENALTY)
        );
    }

    private AttendanceRecord createRecord(Booking booking, String operatorUserId) {
        Instant now = Instant.now();
        AttendanceRecord record = new AttendanceRecord();
        record.setId(IdGenerator.create("attendance"));
        record.setBookingId(booking.getId());
        record.setUserId(booking.getUserId());
        record.setRoomId(booking.getRoomId());
        record.setSimulatedByAdminId(operatorUserId);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        return record;
    }

    private AttendanceDtos.AttendanceSessionView toSessionView(Booking booking) {
        Room room = roomRepository.findById(booking.getRoomId()).orElse(null);
        AppUser user = userRepository.findById(booking.getUserId()).orElse(null);
        AttendanceRecord record = attendanceRecordRepository.findByBookingId(booking.getId()).orElse(null);
        return new AttendanceDtos.AttendanceSessionView(
                viewMapper.toBooking(booking, room, user),
                record == null ? null : viewMapper.toAttendance(record)
        );
    }

    private Booking requireOwnedApprovedBooking(String readerId, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ApiException(404, "Booking not found."));
        if (!booking.getUserId().equals(readerId)) {
            throw new ApiException(403, "You can only manage your own bookings.");
        }
        if (booking.getStatus() != BookingStatus.approved) {
            throw new ApiException(409, "Only approved bookings can use attendance.");
        }
        return booking;
    }

    private void applyCreditChange(String userId, int delta) {
        AppUser reader = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(404, "Reader not found."));
        int currentCredit = reader.getCreditScore() == null ? AppUser.INITIAL_CREDIT_SCORE : reader.getCreditScore();
        int currentDeducted = reader.getTotalCreditDeducted() == null ? 0 : reader.getTotalCreditDeducted();
        reader.setCreditScore(Math.min(AppUser.INITIAL_CREDIT_SCORE, Math.max(0, currentCredit + delta)));
        if (delta < 0) {
            reader.setTotalCreditDeducted(currentDeducted + Math.abs(delta));
        }
        userRepository.save(reader);
    }
}
