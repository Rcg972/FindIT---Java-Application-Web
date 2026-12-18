import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class InitDb {
    public static void main(String[] args) throws Exception {
        Class.forName("org.postgresql.Driver");
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres", "postgres", "");
             Statement stmt = conn.createStatement()) {

            try (ResultSet rsRole = stmt.executeQuery("SELECT 1 FROM pg_roles WHERE rolname = 'findit_app'")) {
                if (!rsRole.next()) {
                    stmt.execute("CREATE ROLE findit_app WITH LOGIN PASSWORD 'findit_dev_2026' NOSUPERUSER NOCREATEDB NOCREATEROLE");
                    System.out.println("[JDBC Init] Role 'findit_app' berhasil dibuat.");
                }
            }

            try (ResultSet rsDb = stmt.executeQuery("SELECT 1 FROM pg_database WHERE datname = 'findit_db'")) {
                if (!rsDb.next()) {
                    stmt.execute("CREATE DATABASE findit_db WITH OWNER = findit_app ENCODING = 'UTF8'");
                    System.out.println("[JDBC Init] Database 'findit_db' berhasil dibuat.");
                }
            }

            stmt.execute("ALTER DATABASE findit_db SET timezone TO 'Asia/Jakarta'");
            stmt.execute("GRANT ALL PRIVILEGES ON DATABASE findit_db TO findit_app");
        }

        try (Connection appConn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/findit_db", "findit_app", "findit_dev_2026");
             Statement appStmt = appConn.createStatement();
             ResultSet rs = appStmt.executeQuery("SELECT current_database(), current_user, current_setting('TIMEZONE'), version()")) {
            if (rs.next()) {
                System.out.println("[JDBC Verify] Terhubung ke DB=" + rs.getString(1)
                        + " | User=" + rs.getString(2)
                        + " | TZ=" + rs.getString(3)
                        + " | " + rs.getString(4).split(",")[0]);
            }
        }
    }
}
