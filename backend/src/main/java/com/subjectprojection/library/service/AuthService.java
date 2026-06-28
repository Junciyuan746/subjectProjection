package com.subjectprojection.library.service;

import com.subjectprojection.library.dto.AuthDtos;
import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.exception.ApiException;
import com.subjectprojection.library.mapper.ViewMapper;
import com.subjectprojection.library.repository.UserRepository;
import com.subjectprojection.library.security.AppUserPrincipal;
import com.subjectprojection.library.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final ViewMapper viewMapper;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository, JwtService jwtService, ViewMapper viewMapper) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.viewMapper = viewMapper;
    }

    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AppUserPrincipal principal = (AppUserPrincipal) auth.getPrincipal();
        AppUser user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ApiException(401, "Invalid credentials."));
        return new AuthDtos.LoginResponse(jwtService.generate(user), viewMapper.toUser(user));
    }

    public AuthDtos.UserView me(String userId) {
        AppUser user = userRepository.findById(userId).orElseThrow(() -> new ApiException(401, "User not found."));
        return viewMapper.toUser(user);
    }
}
