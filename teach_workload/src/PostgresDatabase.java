import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class PostgresDatabase {

    private static final PostgresDatabase INSTANCE = new PostgresDatabase();

    private PostgresDatabase() {
    }

    public static PostgresDatabase getInstance() {
        return INSTANCE;
    }

    public Connection openConnection(String url, String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
