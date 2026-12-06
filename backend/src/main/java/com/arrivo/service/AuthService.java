package com.arrivo.service;

import com.arrivo.entity.User;
import com.arrivo.repository.UserRepository;
import com.arrivo.entity.PasswordResetToken;
import com.arrivo.repository.PasswordResetTokenRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey secretKey;
    private final PasswordResetTokenRepository resetTokenRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetTokenRepository resetTokenRepository,
            @Value("${app.jwt.secret:arrivo-development-secret-key-change-in-production}")
            String secret) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.resetTokenRepository = resetTokenRepository;
        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));
    }

    public Map<String, Object> login(String email, String password) {
        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email and password are required");
        }

        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"));

        if (user.getPassword() == null
                || !passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User account is inactive");
        }

        Instant now = Instant.now();
        String token = Jwts.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole())
                .claim("organizationId",
                        user.getOrganization() == null
                                ? null
                                : user.getOrganization().getId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(24 * 60 * 60)))
                .signWith(secretKey)
                .compact();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("tokenType", "Bearer");
        result.put("userId", user.getId());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("organizationId",
                user.getOrganization() == null
                        ? ""
                        : user.getOrganization().getId());
        return result;
    }

    public Map<String, String> requestPasswordReset(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required");
        }

        userRepository.findByEmailIgnoreCase(email.trim()).ifPresent(user -> {
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUser(user);
            resetToken.setToken(UUID.randomUUID().toString());
            resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            resetToken.setUsed(false);
            resetTokenRepository.save(resetToken);
        });

        return Map.of(
                "message",
                "If the email is registered, a reset token will be issued");
    }

    public Map<String, String> resetPassword(
            String token,
            String newPassword) {
        if (token == null || token.isBlank()
                || newPassword == null || newPassword.length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Token is required and password must be at least 8 characters");
        }

        PasswordResetToken resetToken = resetTokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid reset token"));

        if (Boolean.TRUE.equals(resetToken.getUsed())
                || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reset token has expired or was already used");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        return Map.of("message", "Password reset successfully");
    }

    public Map<String, Object> refreshToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "A valid token is required");
        }

        String subject;
        try {
            subject = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token");
        }

        User user = userRepository.findById(Long.valueOf(subject))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User no longer exists"));

        Instant now = Instant.now();
        String newToken = Jwts.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole())
                .claim("organizationId",
                        user.getOrganization() == null
                                ? null
                                : user.getOrganization().getId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(24 * 60 * 60)))
                .signWith(secretKey)
                .compact();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", newToken);
        result.put("tokenType", "Bearer");
        result.put("userId", user.getId());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("organizationId",
                user.getOrganization() == null
                        ? ""
                        : user.getOrganization().getId());
        return result;
    }
}
