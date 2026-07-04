package util.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public final class PreparedStatementProvider {

    private PreparedStatementProvider() {
    }

    public static PreparedStatement prepare(Connection conn, String sql) throws SQLException {
        return prepare(conn, sql, false, true);
    }

    public static PreparedStatement prepare(Connection conn, String sql,
                                            boolean returnGeneratedKeys) throws SQLException {
        return prepare(conn, sql, returnGeneratedKeys, true);
    }

    @SuppressWarnings("SqlSourceToSinkFlow")
    public static PreparedStatement prepare(Connection conn, String sql,
                                            boolean returnGeneratedKeys,
                                            boolean autoCommit) throws SQLException {
        conn.setAutoCommit(autoCommit);
        return returnGeneratedKeys
                ? conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                : conn.prepareStatement(sql);
    }
}
