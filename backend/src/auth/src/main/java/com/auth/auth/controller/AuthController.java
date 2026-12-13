package com.auth.auth.controller;

import com.auth.auth.config.LoginRateLimiter;
import com.auth.auth.dto.AuthResponse;
import com.auth.auth.dto.LoginRequest;
import com.auth.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final LoginRateLimiter loginRateLimiter;

    public AuthController(AuthService service, LoginRateLimiter loginRateLimiter) {
        this.service = service;
        this.loginRateLimiter = loginRateLimiter;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest servletRequest
    ) {
        if (!loginRateLimiter.tryAcquire(servletRequest.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, Long.toString(LoginRateLimiter.WINDOW_SECONDS))
                .build();
        }
        return ResponseEntity.ok(service.login(request));
    }
}
