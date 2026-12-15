package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.RoleRequest;
import com.joyfe.tcgvault.dto.UserResponse;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.service.AuthService;
import com.joyfe.tcgvault.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Gestión de cuentas: todos sus endpoints son solo para administradores
@RestController
@RequestMapping("/api/v1/users")
public class AdminController {

    private final AuthService authService;
    private final UserService userService;

    public AdminController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> findAll(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.requireAdmin(authorization);
        return userService.findAll();
    }

    @PatchMapping("/{id}")
    public UserResponse changeRole(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id,
            @RequestBody RoleRequest request) {
        User admin = authService.requireAdmin(authorization);
        return userService.changeRole(admin, id, request.role());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        User admin = authService.requireAdmin(authorization);
        userService.delete(admin, id);
        return ResponseEntity.noContent().build();
    }
}
