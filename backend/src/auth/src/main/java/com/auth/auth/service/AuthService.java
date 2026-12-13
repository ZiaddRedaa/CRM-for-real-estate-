package com.auth.auth.service;

import com.auth.auth.dto.AuthResponse;
import com.auth.auth.dto.LoginRequest;
import com.auth.auth.entity.Status;
import com.auth.auth.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository repository;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, AuthenticationManager authManager, JwtService jwtService) {
        this.repository = repository;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException | AccountStatusException failure) {
            throw invalidCredentials();
        }

        var user = repository.findByEmail(email)
            .filter(account -> account.getStatus() == Status.ACTIVE)
            .orElseThrow(this::invalidCredentials);

        return new AuthResponse(jwtService.generateToken(user), "Bearer", JwtService.EXPIRES_IN_SECONDS);
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials or inactive account");
    }
}
