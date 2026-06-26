package com.devtask.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Simple password hashing utility.
 *
 * NOTE: For a real production system you would use BCrypt or Argon2.
 * This project uses salted SHA-256, which is good enough to demonstrate
 * "never store plaintext passwords" without pulling in extra dependencies
 * for a beginner-friendly, interview-explainable project.
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Hashes a plaintext password with a random salt.
     * Output format: base64(salt) + ":" + base64(hash)
     * Storing the salt alongside the hash lets us verify later without
     * needing a separate salt column.
     */
    public static String hash(String plainTextPassword) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = digest(plainTextPassword, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a plaintext password against a stored "salt:hash" string.
     */
    public static boolean verify(String plainTextPassword, String storedHash) {
        if (storedHash == null || !storedHash.contains(":")) {
            return false;
        }
        String[] parts = storedHash.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
        byte[] actualHash = digest(plainTextPassword, salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private static byte[] digest(String plainTextPassword, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            return md.digest(plainTextPassword.getBytes());
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to exist on every JVM, so this should never happen.
            throw new IllegalStateException("Hashing algorithm not available: " + ALGORITHM, e);
        }
    }
}
