package repository.impl;

import model.Writer;
import repository.WriterRepository;
import util.db.DataSourceFactory;
import util.db.PreparedStatementProvider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcWriterRepositoryImpl implements WriterRepository {

    private static final String INSERT_SQL =
            "INSERT INTO writer (first_name, last_name) VALUES (?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE writer SET first_name = ?, last_name = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM writer WHERE id = ?";

    private static final String SELECT_ALL =
            "SELECT id, first_name, last_name FROM writer";

    private static final String SELECT_BY_ID =
            "SELECT id, first_name, last_name FROM writer WHERE id = ?";

    @Override
    public Writer add(Writer writer) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, INSERT_SQL, true)) {

            ps.setString(1, writer.getFirstName());
            ps.setString(2, writer.getLastName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    writer.setId(keys.getLong(1));
                    return writer;
                }
                throw new SQLException("INSERT не вернул сгенерённый ключ");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean update(Writer entity) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, UPDATE_SQL)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setLong(3, entity.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(Long id) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, DELETE_SQL)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Writer> findById(Long id) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_BY_ID)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Writer writer = new Writer(rs.getString("first_name"),
                            rs.getString("last_name"));

                    writer.setId(rs.getLong("id"));
                    return Optional.of(writer);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<Writer> findAll() {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_ALL)) {

            List<Writer> writers = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Writer writer = new Writer(rs.getString("first_name"), rs.getString("last_name"));
                    writer.setId(rs.getLong("id"));
                    writers.add(writer);
                }
            }
            return writers;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
