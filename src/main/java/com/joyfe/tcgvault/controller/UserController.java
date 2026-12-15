package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.ProfileRequest;
import com.joyfe.tcgvault.dto.UserResponse;
import com.joyfe.tcgvault.service.AuthService;
import com.joyfe.tcgvault.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// "me" es el usuario del token: nadie puede ver ni cambiar el perfil de otro
@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final AuthService authService;
    private final UserService userService;

    public UserController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping
    public UserResponse findProfile(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return userService.findProfile(authService.requireUser(authorization));
    }

    @PutMapping
    public UserResponse updateProfile(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ProfileRequest request) {
        return userService.updateProfile(authService.requireUser(authorization), request);
    }
}
