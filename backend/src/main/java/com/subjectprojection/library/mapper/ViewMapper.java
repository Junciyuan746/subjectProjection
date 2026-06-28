package com.subjectprojection.library.mapper;

import com.subjectprojection.library.common.JsonHelper;
import com.subjectprojection.library.dto.AttendanceDtos;
import com.subjectprojection.library.dto.AuditDtos;
import com.subjectprojection.library.dto.AuthDtos;
import com.subjectprojection.library.dto.BookingDtos;
import com.subjectprojection.library.dto.RoomDtos;
import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.entity.AttendanceRecord;
import com.subjectprojection.library.entity.AuditLog;
import com.subjectprojection.library.entity.Booking;
import com.subjectprojection.library.entity.Room;
import org.springframework.stereotype.Component;

@Component
public class ViewMapper {
    public AuthDtos.UserView toUser(AppUser user) {
        return new AuthDtos.UserView(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreditScore() == null ? AppUser.INITIAL_CREDIT_SCORE : user.getCreditScore(),
                user.getCancelCount() == null ? 0 : user.getCancelCount(),
                user.getTotalCreditDeducted() == null ? 0 : user.getTotalCreditDeducted(),
                user.getCreatedAt()
        );
    }

    public RoomDtos.RoomView toRoom(Room room) {
        return new RoomDtos.RoomView(
                room.getId(),
                room.getName(),
                room.getLocation(),
                room.getCapacity(),
                JsonHelper.readStringSet(room.getEquipmentJson()),
                room.getStatus(),
                room.getCreatedAt(),
                room.getUpdatedAt()
        );
    }

    public BookingDtos.BookingView toBooking(Booking booking, Room room, AppUser user) {
        return new BookingDtos.BookingView(
                booking.getId(),
                booking.getRoomId(),
                booking.getUserId(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getPurpose(),
                booking.getStatus(),
                booking.getRejectReason(),
                booking.getCreatedByAdminId(),
                booking.getCreatedAt(),
                booking.getUpdatedAt(),
                room == null ? null : toRoom(room),
                user == null ? null : toUser(user)
        );
    }

    public AttendanceDtos.AttendanceView toAttendance(AttendanceRecord record) {
        return new AttendanceDtos.AttendanceView(
                record.getId(),
                record.getBookingId(),
                record.getUserId(),
                record.getRoomId(),
                record.getCheckInAt(),
                record.getCheckOutAt(),
                record.getStatus(),
                record.getCreditDelta() == null ? 0 : record.getCreditDelta(),
                record.getNote(),
                record.getSimulatedByAdminId(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    public AuditDtos.AuditLogView toAudit(AuditLog log) {
        return new AuditDtos.AuditLogView(
                log.getId(),
                log.getAdminUserId(),
                log.getAction(),
                log.getTargetType(),
                log.getTargetId(),
                JsonHelper.readMap(log.getMetadataJson()),
                log.getCreatedAt()
        );
    }
}
