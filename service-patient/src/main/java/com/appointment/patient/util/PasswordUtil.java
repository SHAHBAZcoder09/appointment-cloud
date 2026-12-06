package com.appointment.patient.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password policy and salted PBKDF2 hashing.
 *
 * <p>Stored format: {@code pbkdf2$<iterations>$<salt>$<hash>}. Values from before
 * hashing was introduced are plain text; they still verify and are upgraded on
 * the next successful login or at startup.
 */
public final class PasswordUtil {

    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final String PREFIX = "pbkdf2$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * @return null when the password is strong, otherwise a short message.
     */
    public static String validate(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must include an uppercase letter.";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must include a lowercase letter.";
        }
        if (!password.matches(".*[0-9].*")) {
            return "Password must include a number.";
        }
        if (!password.matches(".*[^A-Za-z0-9\\s].*")) {
            return "Password must include a special character such as @, #, $ or !.";
        }
        if (password.matches(".*\\s.*")) {
            return "Password cannot contain spaces.";
        }
        return null;
    }

    public static boolean needsUpgrade(String stored) {
        return stored != null && !stored.startsWith(PREFIX);
    }

    public static String hash(String raw) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(raw, salt, ITERATIONS, KEY_BITS);
        return PREFIX + ITERATIONS + "$" + encode(salt) + "$" + encode(derived);
    }

    public static boolean matches(String raw, String stored) {
        if (raw == null || stored == null) return false;
        if (!stored.startsWith(PREFIX)) {
            // Legacy plain-text password: keep the old login working.
            return MessageDigest.isEqual(
                    raw.getBytes(StandardCharsets.UTF_8),
                    stored.getBytes(StandardCharsets.UTF_8));
        }
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) return false;
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = decode(parts[2]);
            byte[] expected = decode(parts[3]);
            byte[] actual = derive(raw, salt, iterations, expected.length * 8);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] derive(String raw, byte[] salt, int iterations, int keyBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(raw.toCharArray(), salt, iterations, keyBits);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] decode(String text) {
        return Base64.getUrlDecoder().decode(text);
    }
}
