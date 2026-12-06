package perpus.util;

import java.sql.*;
import java.util.*;

/** Helper kecil di atas PreparedStatement. Semua nilai user lewat parameter (?) -> aman dari SQL injection. */
public final class Sql {
    private Sql() {}

    private static void bind(PreparedStatement ps, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
    }

    public static List<Object[]> rows(Connection c, String sql, Object... p) throws SQLException {
        try (var ps = c.prepareStatement(sql)) {
            bind(ps, p);
            try (var rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                var out = new ArrayList<Object[]>();
                while (rs.next()) {
                    Object[] r = new Object[n];
                    for (int i = 0; i < n; i++) r[i] = rs.getObject(i + 1);
                    out.add(r);
                }
                return out;
            }
        }
    }
    public static List<Object[]> rows(String sql, Object... p) throws SQLException {
        try (var c = Db.open()) { return rows(c, sql, p); }
    }
    public static Object scalar(Connection c, String sql, Object... p) throws SQLException {
        var r = rows(c, sql, p);
        return r.isEmpty() ? null : r.get(0)[0];
    }
    public static long count(Connection c, String sql, Object... p) throws SQLException {
        Object o = scalar(c, sql, p);
        return o == null ? 0 : ((Number) o).longValue();
    }
    public static int update(Connection c, String sql, Object... p) throws SQLException {
        try (var ps = c.prepareStatement(sql)) { bind(ps, p); return ps.executeUpdate(); }
    }
    public static int update(String sql, Object... p) throws SQLException {
        try (var c = Db.open()) { return update(c, sql, p); }
    }
    public static int insert(Connection c, String sql, Object... p) throws SQLException {
        try (var ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (var k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }
}
