package com.warehouse.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Turns a password into a hash that cannot be turned back, so real passwords are never stored.
 * A random "salt" is added, so two users with the same password have different hashes.
 */
final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int HASH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final String SEPARATOR = ":";

    private PasswordHasher() {
    }

    /**
     * @param password the password typed by the user
     * @return text to store: {@code salt:hash}
     */
    static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + SEPARATOR + encoder.encodeToString(calculate(password, salt));
    }

    /**
     * @param password the password typed by the user
     * @param stored   the stored text made by {@link #hash(String)}
     * @return {@code true} if the password is correct
     */
    static boolean matches(String password, String stored) {
        String[] parts = stored.split(SEPARATOR);
        if (parts.length != 2) {
            return false;
        }
        Base64.Decoder decoder = Base64.getDecoder();
        try {
            return MessageDigest.isEqual(decoder.decode(parts[1]), calculate(password, decoder.decode(parts[0])));
        } catch (IllegalArgumentException e) {
            // the stored text is damaged, so no password can be correct
            return false;
        }
    }

    private static byte[] calculate(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
