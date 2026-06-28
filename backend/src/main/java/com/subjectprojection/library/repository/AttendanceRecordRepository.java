package com.subjectprojection.library.repository;

import com.subjectprojection.library.entity.AttendanceRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, String> {
    Optional<AttendanceRecord> findByBookingId(String bookingId);

    List<AttendanceRecord> findAllByOrderByCreatedAtDesc();
}
