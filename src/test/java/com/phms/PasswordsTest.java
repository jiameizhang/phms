package com.phms;

import com.phms.utils.Passwords;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    @Test void roundTripAndSalt() {
        String secret = java.util.UUID.randomUUID().toString();
        String hash = Passwords.hash(secret);
        assertNotEquals(hash, Passwords.hash(secret));
        assertTrue(Passwords.matches(secret, hash));
        assertFalse(Passwords.matches(secret + "x", hash));
    }
    @Test void refusesInvalidInput() {
        assertFalse(Passwords.matches("x", null));
        assertFalse(Passwords.matches("x", "malformed"));
        assertThrows(IllegalArgumentException.class, () -> Passwords.hash(" "));
    }
}
