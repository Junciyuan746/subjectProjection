package com.subjectprojection.library.service;

import com.subjectprojection.library.dto.AuditDtos;
import com.subjectprojection.library.dto.AuthDtos;
import com.subjectprojection.library.enums.RoleType;
import com.subjectprojection.library.mapper.ViewMapper;
import com.subjectprojection.library.repository.AuditLogRepository;
import com.subjectprojection.library.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminQueryService {
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final ViewMapper viewMapper;

    public AdminQueryService(UserRepository userRepository, AuditLogRepository auditLogRepository, ViewMapper viewMapper) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.viewMapper = viewMapper;
    }

    public List<AuthDtos.UserView> readers() {
        return userRepository.findByRole(RoleType.reader).stream().map(viewMapper::toUser).toList();
    }

    public List<AuditDtos.AuditLogView> logs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc().stream().map(viewMapper::toAudit).toList();
    }
}
