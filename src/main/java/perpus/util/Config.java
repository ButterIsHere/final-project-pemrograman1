package perpus.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;

/** Membaca db.properties (di folder kerja) lalu ditimpa environment variable bila ada. */
public final class Config {
    private static final Properties P = new Properties();
    static {
        Path f = Path.of("db.properties");
        if (Files.exists(f)) {
            try (var in = Files.newBufferedReader(f)) { P.load(in); }
            catch (IOException e) { System.err.println("Gagal membaca db.properties: " + e); }
        }
    }
    private Config() {}

    private static String get(String key, String env, String def) {
        String v = System.getenv(env);
        return v != null ? v : P.getProperty(key, def);
    }
    public static String url() {
        return get("db.url", "PERPUS_DB_URL",
            "jdbc:mysql://localhost:3306/perpustakaan?sslMode=DISABLED&allowPublicKeyRetrieval=true");
    }
    public static String user() { return get("db.user", "PERPUS_DB_USER", "root"); }
    public static String password() { return get("db.password", "PERPUS_DB_PASSWORD", ""); }
}
