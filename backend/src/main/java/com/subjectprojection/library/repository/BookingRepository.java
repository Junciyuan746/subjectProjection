package com.subjectprojection.library.repository;

import com.subjectprojection.library.entity.Booking;
import com.subjectprojection.library.enums.BookingStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Booking> findByRoomIdAndStatusIn(String roomId, Collection<BookingStatus> statuses);
    boolean existsByRoomIdAndStatusIn(String roomId, Collection<BookingStatus> statuses);

    @Query("""
            select count(b) > 0 from Booking b
            where b.roomId = :roomId
            and b.status in :statuses
            and b.startTime < :endTime
            and b.endTime > :startTime
            and (:ignoredId is null or b.id <> :ignoredId)
            """)
    boolean hasOverlap(
            @Param("roomId") String roomId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime,
            @Param("statuses") Collection<BookingStatus> statuses,
            @Param("ignoredId") String ignoredId
    );
}
