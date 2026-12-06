package com.arrivo;

import com.arrivo.entity.User;
import com.arrivo.repository.UserRepository;
import com.arrivo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;
import java.lang.reflect.Field;
import com.arrivo.repository.PasswordResetTokenRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTests {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                mock(PasswordResetTokenRepository.class),
                "arrivo-test-secret-key-that-is-long-enough");
    }

    @Test
    void loginReturnsJwtForValidCredentials() {
        User user = new User();
        user.setFullName("Test Resident");
        user.setEmail("resident@arrivo.test");
        user.setRole("RESIDENT");
        user.setStatus("ACTIVE");
        user.setPassword(passwordEncoder.encode("password123"));
        setUserId(user, 10L);

        when(userRepository.findByEmailIgnoreCase("resident@arrivo.test"))
                .thenReturn(Optional.of(user));

        Map<String, Object> result =
                authService.login("resident@arrivo.test", "password123");

        assertNotNull(result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals("RESIDENT", result.get("role"));
    }

    @Test
    void loginRejectsInvalidPassword() {
        User user = new User();
        user.setStatus("ACTIVE");
        user.setPassword(passwordEncoder.encode("correct-password"));

        when(userRepository.findByEmailIgnoreCase("resident@arrivo.test"))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(
                        "resident@arrivo.test",
                        "wrong-password"));

        assertEquals(401, exception.getStatusCode().value());
    }

    private void setUserId(User user, Long id) {
        try {
            Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
