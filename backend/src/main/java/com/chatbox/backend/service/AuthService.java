package com.chatbox.backend.service;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.chatbox.backend.dto.AuthRequest;
import com.chatbox.backend.dto.AuthResponse;
import com.chatbox.backend.model.AppUser;
import com.chatbox.backend.repository.AppUserRepository;
import com.chatbox.backend.security.JwtService;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(AuthRequest request) {
        String username = normalize(request.username());
        if (appUserRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        AppUser user = new AppUser(username, passwordEncoder.encode(request.password()), Instant.now());
        appUserRepository.save(user);
        return new AuthResponse(jwtService.generateToken(username), username);
    }

    public AuthResponse login(AuthRequest request) {
        String username = normalize(request.username());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, request.password()));
        return new AuthResponse(jwtService.generateToken(username), username);
    }

    private String normalize(String username) {
        return username == null ? "" : username.trim();
    }
}
