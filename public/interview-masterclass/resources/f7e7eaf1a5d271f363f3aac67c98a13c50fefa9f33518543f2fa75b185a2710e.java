import java.sql.*;
import java.util.*;

// Java 21, PostgreSQL. Only temporary data in one session.
// Run without arguments for offline checks. Pass "db" for integration checks.
public class JdbcLab {
    static String sort(String key) {
        return switch (key) {
            case "id" -> "id";
            case "amount" -> "amount, id";
            default -> throw new IllegalArgumentException("Unknown sort");
        };
    }
    static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }
    static void verifyCounts(int[] counts, int expected) {
        check(counts.length == expected, "Incomplete batch");
        for (int n : counts)
            check(n == 1 || n == Statement.SUCCESS_NO_INFO, "Unexpected insert count " + n);
    }
    static void insert(Connection c, int rows, int batch) throws SQLException {
        if (batch <= 0 || rows < 0) throw new IllegalArgumentException();
        try (var p = c.prepareStatement(
                "INSERT INTO pg_temp.lab_trade(id,desk,amount) VALUES (?,?,?)")) {
            int pending = 0;
            for (int i = 1; i <= rows; i++) {
                p.setInt(1,i);
                p.setString(2,i % 2 == 0 ? "FX" : "O'Brien");
                p.setLong(3,10L*i);
                p.addBatch();
                if (++pending == batch || i == rows) {
                    verifyCounts(p.executeBatch(), pending);
                    p.clearBatch();
                    pending = 0;
                }
            }
        }
    }
    static long scan(Connection c, String desk, String key) throws SQLException {
        String sql = "SELECT amount FROM pg_temp.lab_trade WHERE desk=? ORDER BY " + sort(key);
        try (var p = c.prepareStatement(sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
            p.setFetchSize(64);
            p.setString(1,desk);
            long total = 0;
            try (var rs = p.executeQuery()) {
                while (rs.next()) total = Math.addExact(total, rs.getLong("amount"));
            }
            return total;
        }
    }
    static void run(Connection c) throws SQLException {
        // Requires a fresh, exclusively owned connection.
        c.setAutoCommit(false);
        try {
            try (var s = c.createStatement()) {
                s.executeUpdate("CREATE TEMP TABLE lab_trade(id int PRIMARY KEY, desk text NOT NULL, amount bigint NOT NULL) ON COMMIT DROP");
            }
            insert(c,1003,250);
            Savepoint checkpoint = c.setSavepoint();
            try {
                insert(c,1,1);
                throw new IllegalStateException("Expected a duplicate");
            } catch (SQLException duplicate) {
                if (!"23505".equals(duplicate.getSQLState())) throw duplicate;
                c.rollback(checkpoint);
            }
            c.releaseSavepoint(checkpoint);
            check(scan(c,"FX","amount") == 501L*502*10, "Even sum");
            check(scan(c,"O'Brien","id") == 502L*502*10, "Odd sum");
            try (var call = c.prepareCall("{? = call upper(?)}")) {
                call.registerOutParameter(1, Types.VARCHAR);
                call.setString(2,"fx");
                call.execute();
                check("FX".equals(call.getString(1)), "Function");
            }
            c.commit();
        } catch (SQLException | RuntimeException | Error failure) {
            try { c.rollback(); } catch (SQLException rollback) { failure.addSuppressed(rollback); }
            throw failure;
        }
    }
    static String env(String name) {
        return Objects.requireNonNull(System.getenv(name), "Set " + name);
    }
    public static void main(String[] args) throws SQLException {
        check(sort("amount").equals("amount, id"), "Sort");
        try { sort("other"); throw new AssertionError(); }
        catch (IllegalArgumentException expected) {}
        verifyCounts(new int[]{1,Statement.SUCCESS_NO_INFO},2);
        for (int[] bad : new int[][]{{0},{Statement.EXECUTE_FAILED},{}}) {
            try { verifyCounts(bad,1); throw new AssertionError(); }
            catch (IllegalStateException expected) {}
        }
        System.out.println("Offline checks passed");
        if (args.length == 0) return;
        if (!Arrays.equals(args,new String[]{"db"})) throw new IllegalArgumentException("Use db");
        try (Connection c = DriverManager.getConnection(env("JDBC_URL"),env("DB_USER"),env("DB_PASSWORD"))) {
            run(c);
        }
        System.out.println("PostgreSQL checks passed");
    }
}
