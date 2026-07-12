package com.mjav.rubberband.security;

import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(
                jwtService,
                "jwtSecret",
                "mjav-test-secret-key-for-jwt-service-tests-12345");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3_600_000L);
    }

    @Test
    void generateTokenCreatesTokenWithUserEmail() {
        User user = createUser(1L, "Admin User", "admin@mjav.ca", UserRole.ADMIN);

        String token = jwtService.generateToken(user);

        assertEquals("admin@mjav.ca", jwtService.extractEmail(token));
    }

    @Test
    void tokenIsValidForMatchingUser() {
        User user = createUser(2L, "Customer User", "customer@mjav.ca", UserRole.CUSTOMER);

        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tokenIsInvalidForDifferentUser() {
        User tokenOwner = createUser(3L, "Customer User", "customer@mjav.ca", UserRole.CUSTOMER);
        User differentUser = createUser(4L, "Other User", "other@mjav.ca", UserRole.CUSTOMER);

        String token = jwtService.generateToken(tokenOwner);

        assertFalse(jwtService.isTokenValid(token, differentUser));
    }

    @Test
    void expiredTokenIsInvalid() {
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", -1_000L);
        User user = createUser(5L, "Staff User", "staff@mjav.ca", UserRole.STAFF);

        String token = jwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token, user));
    }

    private User createUser(Long id, String fullName, String email, UserRole role) {
        User user = new User(fullName, email, "encoded-password", role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
