package com.subjectprojection.library.entity;

import com.subjectprojection.library.enums.AttendanceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
    @Id
    private String id;
    @Column(name = "booking_id", unique = true, nullable = false)
    private String bookingId;
    @Column(name = "user_id", nullable = false)
    private String userId;
    @Column(name = "room_id", nullable = false)
    private String roomId;
    @Column(name = "check_in_at")
    private Instant checkInAt;
    @Column(name = "check_out_at")
    private Instant checkOutAt;
    @Enumerated(EnumType.STRING)
    private AttendanceStatus status;
    @Column(name = "credit_delta")
    private Integer creditDelta;
    @Column(name = "simulated_by_admin_id")
    private String simulatedByAdminId;
    private String note;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public Instant getCheckInAt() { return checkInAt; }
    public void setCheckInAt(Instant checkInAt) { this.checkInAt = checkInAt; }
    public Instant getCheckOutAt() { return checkOutAt; }
    public void setCheckOutAt(Instant checkOutAt) { this.checkOutAt = checkOutAt; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public Integer getCreditDelta() { return creditDelta; }
    public void setCreditDelta(Integer creditDelta) { this.creditDelta = creditDelta; }
    public String getSimulatedByAdminId() { return simulatedByAdminId; }
    public void setSimulatedByAdminId(String simulatedByAdminId) { this.simulatedByAdminId = simulatedByAdminId; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
