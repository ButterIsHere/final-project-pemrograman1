package perpus.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.HexFormat;

/**
 * Pengganti SHA-256 polos di modul 19. SHA-256 tanpa salt mudah ditebak dengan rainbow table;
 * PBKDF2 (ada di JDK, tanpa library tambahan) memakai salt acak + ribuan iterasi.
 * Format tersimpan: pbkdf2$iterasi$salt$hash
 */
public final class Passwords {
    private static final int ITER = 210_000;
    private Passwords() {}

    public static String hash(char[] pw) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            return "pbkdf2$" + ITER + "$" + HexFormat.of().formatHex(salt) + "$" + HexFormat.of().formatHex(derive(pw, salt, ITER));
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }

    public static boolean verify(char[] pw, String stored) {
        try {
            String[] s = stored.split("\\$");
            if (s.length != 4 || !s[0].equals("pbkdf2")) return false;
            byte[] expected = HexFormat.of().parseHex(s[3]);
            byte[] actual = derive(pw, HexFormat.of().parseHex(s[2]), Integer.parseInt(s[1]));
            return MessageDigest.isEqual(expected, actual);
        } catch (GeneralSecurityException | IllegalArgumentException e) { return false; }
    }

    private static byte[] derive(char[] pw, byte[] salt, int iter) throws GeneralSecurityException {
        var spec = new PBEKeySpec(pw, salt, iter, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }
}
