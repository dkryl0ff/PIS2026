import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public final class PostgresDatabase {

    private static final PostgresDatabase INSTANCE = new PostgresDatabase();

    private PostgresDatabase() {}

    public static PostgresDatabase getInstance() {
        return INSTANCE;
    }

    public CachedRowSet query(
            String url, String user, String password, String sql, Object... values)
            throws SQLException {
        try (Connection connection = DriverManager.getConnection(url, user, password);
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet rows = statement.executeQuery()) {
                // Копируем строки, чтобы их можно было прочитать после закрытия соединения.
                CachedRowSet result = RowSetProvider.newFactory().createCachedRowSet();
                result.populate(rows);
                return result;
            }
        }
    }

    public int update(String url, String user, String password, String sql, Object... values)
            throws SQLException {
        try (Connection connection = DriverManager.getConnection(url, user, password);
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    private void bind(PreparedStatement statement, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }
}
