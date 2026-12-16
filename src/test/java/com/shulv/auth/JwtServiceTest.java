package com.shulv.auth;

import com.shulv.common.AuthUser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtServiceTest {

    @Test
    void roundTripKeepsUser() {
        JwtService jwtService = new JwtService("test-secret-key-0123456789", 2);
        String token = jwtService.create(7L, "小舒");
        AuthUser user = jwtService.readUser("Bearer " + token);
        assertEquals(7L, user.getId());
        assertEquals("小舒", user.getUsername());
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwtService = new JwtService("test-secret-key-0123456789", 2);
        String token = jwtService.create(7L, "小舒");
        assertNull(jwtService.readUser("Bearer " + token + "x"));
        assertNull(jwtService.readUser(null));
    }
}
