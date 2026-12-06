package com.arrivo.controller;

import com.arrivo.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        return authService.login(
                request.get("email"),
                request.get("password"));
    }

    @PostMapping("/refresh")
    public Map<String, Object> refresh(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.startsWith("Bearer ")
                ? authorization.substring(7)
                : authorization;
        return authService.refreshToken(token);
    }

    @PostMapping("/password-reset/request")
    public Map<String, String> requestPasswordReset(
            @RequestBody Map<String, String> request) {
        return authService.requestPasswordReset(
                request.get("email"));
    }

    @PostMapping("/password-reset/confirm")
    public Map<String, String> confirmPasswordReset(
            @RequestBody Map<String, String> request) {
        return authService.resetPassword(
                request.get("token"),
                request.get("newPassword"));
    }
}
