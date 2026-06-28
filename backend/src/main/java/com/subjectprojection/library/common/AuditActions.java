package com.subjectprojection.library.common;

public final class AuditActions {
    public static final String ROOM_CREATED = "room_created";
    public static final String ROOM_UPDATED = "room_updated";
    public static final String ROOM_DELETED = "room_deleted";
    public static final String ROOM_STATUS_CHANGED = "room_status_changed";
    public static final String BOOKING_CREATED_BY_ADMIN = "booking_created_by_admin";
    public static final String BOOKING_APPROVED = "booking_approved";
    public static final String BOOKING_REJECTED = "booking_rejected";
    public static final String BOOKING_CANCELLED_BY_ADMIN = "booking_cancelled_by_admin";
    public static final String ATTENDANCE_CHECK_IN = "attendance_check_in";
    public static final String ATTENDANCE_CHECK_OUT = "attendance_check_out";
    public static final String ATTENDANCE_NO_SHOW = "attendance_no_show";

    private AuditActions() {}
}
