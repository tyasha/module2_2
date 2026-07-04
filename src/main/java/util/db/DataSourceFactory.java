package util.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DataSourceFactory {

    private static final String URL;
    private static final String LOGIN;
    private static final String PASS;

    static {
        Properties props = new Properties();
        try (InputStream in = DataSourceFactory.class
                .getClassLoader()
                .getResourceAsStream("db/db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        URL = props.getProperty("url");
        LOGIN = props.getProperty("user");
        PASS = props.getProperty("password");
    }

    private DataSourceFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, LOGIN, PASS);
    }
}
