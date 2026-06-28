package com.subjectprojection.library.dto;

import java.time.Instant;
import java.util.Map;

public final class AuditDtos {
    private AuditDtos() {}

    public record AuditLogView(
            String id,
            String adminUserId,
            String action,
            String targetType,
            String targetId,
            Map<String, Object> metadata,
            Instant createdAt
    ) {}
}
