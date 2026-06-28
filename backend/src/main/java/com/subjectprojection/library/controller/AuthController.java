package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.AuthDtos;
import com.subjectprojection.library.security.AppUserPrincipal;
import com.subjectprojection.library.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public Map<String, AuthDtos.UserView> me(@AuthenticationPrincipal AppUserPrincipal principal) {
        return Map.of("user", authService.me(principal.getId()));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("message", "ok");
    }
}
