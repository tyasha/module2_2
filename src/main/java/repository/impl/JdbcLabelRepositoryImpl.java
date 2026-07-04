package repository.impl;

import exception.DuplicateLabelException;
import model.Label;
import repository.LabelRepository;
import util.db.DataSourceFactory;
import util.db.PreparedStatementProvider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JdbcLabelRepositoryImpl implements LabelRepository {

    private static final String INSERT_SQL =
            "INSERT INTO label (name) VALUES (?)";

    private static final String UPDATE_SQL =
            "UPDATE label SET name = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM label WHERE id = ?";

    private static final String SELECT_ALL =
            "SELECT id, name FROM label";

    private static final String SELECT_BY_ID =
            "SELECT id, name FROM label WHERE id = ?";

    private static final String SELECT_BY_NAME =
            "SELECT id, name FROM label WHERE name = ?";

    @Override
    public Label add(Label label) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, INSERT_SQL, true)) {

            ps.setString(1, label.getName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    label.setId(keys.getLong(1));
                    return label;
                }
                throw new SQLException("INSERT не вернул сгенерённый ключ");
            }
        } catch (SQLException e) {
            if (Objects.equals(e.getSQLState(), "23505")) {
                throw new DuplicateLabelException(e.getMessage());
            }

            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean update(Label entity) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, UPDATE_SQL)) {

            ps.setString(1, entity.getName());
            ps.setLong(2, entity.getId());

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
    public Optional<Label> findById(Long id) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_BY_ID)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Label label = new Label(rs.getString("name"));
                    label.setId(rs.getLong("id"));
                    return Optional.of(label);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public List<Label> findAll() {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_ALL)) {

            List<Label> labels = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Label label = new Label(rs.getString("name"));
                    label.setId(rs.getLong("id"));
                    labels.add(label);
                }
            }
            return labels;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Label> findByName(String name) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_BY_NAME)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Label label = new Label(rs.getString("name"));
                    label.setId(rs.getLong("id"));
                    return Optional.of(label);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }
}
