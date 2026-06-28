package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.AuditDtos;
import com.subjectprojection.library.dto.AuthDtos;
import com.subjectprojection.library.service.AdminQueryService;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('admin')")
public class AdminController {
    private final AdminQueryService adminQueryService;

    public AdminController(AdminQueryService adminQueryService) {
        this.adminQueryService = adminQueryService;
    }

    @GetMapping("/users/readers")
    public Map<String, List<AuthDtos.UserView>> readers() {
        return Map.of("readers", adminQueryService.readers());
    }

    @GetMapping("/logs")
    public Map<String, List<AuditDtos.AuditLogView>> logs() {
        return Map.of("logs", adminQueryService.logs());
    }
}
