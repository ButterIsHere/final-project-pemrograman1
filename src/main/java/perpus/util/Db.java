package perpus.util;

import java.sql.*;

/** Driver com.mysql.cj.jdbc.Driver terdaftar otomatis (JDBC 4) - tidak perlu Class.forName seperti di modul. */
public final class Db {
    private Db() {}
    public static Connection open() throws SQLException {
        return DriverManager.getConnection(Config.url(), Config.user(), Config.password());
    }
}
