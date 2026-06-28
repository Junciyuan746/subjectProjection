package com.subjectprojection.library.repository;

import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.enums.RoleType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<AppUser, String> {
    Optional<AppUser> findByUsername(String username);
    List<AppUser> findByRole(RoleType role);
}
