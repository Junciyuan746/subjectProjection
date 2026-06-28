package com.subjectprojection.library.service;

import com.subjectprojection.library.common.IdGenerator;
import com.subjectprojection.library.common.JsonHelper;
import com.subjectprojection.library.entity.AuditLog;
import com.subjectprojection.library.repository.AuditLogRepository;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String adminUserId, String action, String targetType, String targetId, Map<String, Object> metadata) {
        AuditLog log = new AuditLog();
        log.setId(IdGenerator.create("audit"));
        log.setAdminUserId(adminUserId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setMetadataJson(JsonHelper.write(metadata == null ? Map.of() : metadata));
        log.setCreatedAt(Instant.now());
        auditLogRepository.save(log);
    }
}
