import java.sql.*;
import java.util.UUID;
import static java.sql.Connection.*;

public class SkewLab {
    static final String table = "skew_" + UUID.randomUUID().toString().replace("-", "");
    static Connection open() throws SQLException {
        return DriverManager.getConnection(System.getenv("LAB_URL"),
                System.getenv("LAB_USER"), System.getenv("LAB_PASSWORD"));
    }
    static int count(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT count(*) FROM " + table + " WHERE active")) {
            rs.next();
            return rs.getInt(1);
        }
    }
    static void run(Statement admin, int level) throws SQLException {
        admin.executeUpdate("UPDATE " + table + " SET active = true");
        boolean aborted = false;
        try (Connection a = open(); Connection b = open()) {
            for (Connection c : new Connection[]{a,b}) {
                c.setTransactionIsolation(level);
                c.setAutoCommit(false);
            }
            try (Statement x = a.createStatement(); Statement y = b.createStatement()) {
                int left = count(x), right = count(y);
                System.out.println("A sees " + left + ", B sees " + right);
                if (left > 1) x.executeUpdate("UPDATE " + table + " SET active=false WHERE id=1");
                if (right > 1) y.executeUpdate("UPDATE " + table + " SET active=false WHERE id=2");
                a.commit();
                b.commit();
            } catch (SQLException failure) {
                for (Connection c : new Connection[]{a,b}) {
                    try { c.rollback(); } catch (SQLException rollback) {
                        failure.addSuppressed(rollback);
                    }
                }
                if (!"40001".equals(failure.getSQLState()) || failure.getSuppressed().length > 0)
                    throw failure;
                aborted = true;
            }
        }
        int remaining = count(admin);
        System.out.println("40001 observed = " + aborted + ", active = " + remaining);
        if (level == TRANSACTION_SERIALIZABLE ? !aborted || remaining < 1 : aborted || remaining != 0)
            throw new AssertionError("Unexpected result");
    }
    public static void main(String[] args) throws SQLException {
        if (System.getenv("LAB_URL") == null) {
            System.out.println("Set LAB_URL, LAB_USER and LAB_PASSWORD for a disposable PostgreSQL database.");
            return;
        }
        try (Connection control = open(); Statement admin = control.createStatement()) {
            admin.execute("CREATE TABLE " + table + " (id int PRIMARY KEY, active boolean NOT NULL)");
            try {
                admin.executeUpdate("INSERT INTO " + table + " VALUES (1,true),(2,true)");
                System.out.println("REPEATABLE READ");
                run(admin, TRANSACTION_REPEATABLE_READ);
                System.out.println("SERIALIZABLE");
                run(admin, TRANSACTION_SERIALIZABLE);
            } finally {
                admin.execute("DROP TABLE " + table);
            }
        }
    }
}
