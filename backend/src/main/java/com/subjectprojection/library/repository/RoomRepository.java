package com.subjectprojection.library.repository;

import com.subjectprojection.library.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, String> {
    boolean existsByName(String name);
}
