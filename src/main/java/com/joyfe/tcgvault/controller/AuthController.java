package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.LoginRequest;
import com.joyfe.tcgvault.dto.RegisterRequest;
import com.joyfe.tcgvault.dto.SessionResponse;
import com.joyfe.tcgvault.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Al registrarse ya queda la sesión abierta
    @PostMapping("/register")
    public ResponseEntity<SessionResponse> register(@RequestBody RegisterRequest request) {
        SessionResponse session = authService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/v1/users/me").build().toUri();
        return ResponseEntity.created(location).body(session);
    }

    @PostMapping("/login")
    public SessionResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.logout(authorization);
        return ResponseEntity.noContent().build();
    }
}
