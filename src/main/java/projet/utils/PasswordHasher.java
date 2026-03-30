package projet.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {
    private static final String ALGO = "PBKDF2WithHmacSHA256";
    private static final int SALT_LEN_BYTES = 16;
    private static final int KEY_LEN_BITS = 256;
    private static final int ITERATIONS = 210_000;
    private static final SecureRandom RNG = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Mot de passe vide.");
        }
        byte[] salt = new byte[SALT_LEN_BYTES];
        RNG.nextBytes(salt);
        byte[] dk = pbkdf2(password, salt, ITERATIONS, KEY_LEN_BITS);
        return "pbkdf2$" + ITERATIONS + "$" + b64(salt) + "$" + b64(dk);
    }

    public static boolean verify(char[] password, String stored) {
        if (password == null || password.length == 0 || stored == null) {
            return false;
        }
        Parsed p = parse(stored);
        if (p == null) {
            return false;
        }
        byte[] dk = pbkdf2(password, p.salt, p.iterations, p.keyLenBits);
        return MessageDigest.isEqual(dk, p.dk);
    }

    public static boolean looksLikeHash(String value) {
        return parse(value) != null;
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLenBits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLenBits);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 indisponible sur cette JVM.", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] b64d(String s) {
        return Base64.getUrlDecoder().decode(s.getBytes(StandardCharsets.US_ASCII));
    }

    private static Parsed parse(String stored) {
        // Format: pbkdf2$iterations$saltB64$dkB64
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) {
                return null;
            }
            if (!"pbkdf2".equals(parts[0])) {
                return null;
            }
            int it = Integer.parseInt(parts[1]);
            if (it < 10_000) {
                return null;
            }
            byte[] salt = b64d(parts[2]);
            byte[] dk = b64d(parts[3]);
            if (salt.length < 8 || dk.length < 16) {
                return null;
            }
            return new Parsed(it, salt, dk, dk.length * 8);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static final class Parsed {
        final int iterations;
        final byte[] salt;
        final byte[] dk;
        final int keyLenBits;

        Parsed(int iterations, byte[] salt, byte[] dk, int keyLenBits) {
            this.iterations = iterations;
            this.salt = salt;
            this.dk = dk;
            this.keyLenBits = keyLenBits;
        }
    }
}
