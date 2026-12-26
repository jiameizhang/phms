package com.phms.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PREFIX = "pbkdf2-sha256:600000:";
    private Passwords() {}

    private static byte[] derive(String value, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(value.toCharArray(), salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        } finally {
            spec.clearPassword();
        }
    }

    public static String hash(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("密码不能为空");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return PREFIX + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derive(value, salt));
    }

    public static boolean matches(String value, String stored) {
        if (value == null || stored == null || !stored.startsWith(PREFIX)) return false;
        String[] fields = stored.substring(PREFIX.length()).split(":", -1);
        if (fields.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(fields[0]);
            return salt.length == 16 && MessageDigest.isEqual(derive(value, salt), Base64.getDecoder().decode(fields[1]));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
