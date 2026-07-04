package repository.impl;

import model.Label;
import model.Post;
import model.PostStatus;
import model.Writer;
import repository.PostRepository;
import util.db.DataSourceFactory;
import util.db.PreparedStatementProvider;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPostRepositoryImpl implements PostRepository {

    private static final String INSERT_SQL =
            "INSERT INTO post (writer_id, content, created, post_status) VALUES (?, ?, ?, ?)";

    private static final String INSERT_POST_LABEL =
            "INSERT INTO post_label (post_id, label_id) VALUES (?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE post SET content = ?, updated = ?, post_status = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM post WHERE id = ?";

    private static final String SELECT_LABELS_BY_POST =
            "SELECT l.id, l.name FROM label l " +
                    "INNER JOIN post_label pl ON l.id = pl.label_id " +
                    "WHERE pl.post_id = ?";

    private static final String SELECT_ALL =
            "SELECT p.id, p.content, p.created, p.updated, p.post_status, p.writer_id, " +
                    "w.first_name, w.last_name " +
                    "FROM post p INNER JOIN writer w ON p.writer_id = w.id " +
                    "WHERE post_status <> 'DELETED'";

    private static final String SELECT_BY_ID =
            "SELECT p.id, p.content, p.created, p.updated, p.post_status, p.writer_id, " +
                    "w.first_name, w.last_name, " +
                    "l.id AS label_id, l.name AS label_name " +
                    "FROM post p " +
                    "INNER JOIN writer w ON p.writer_id = w.id " +
                    "LEFT JOIN post_label pl ON pl.post_id = p.id " +
                    "LEFT JOIN label l ON l.id = pl.label_id " +
                    "WHERE p.id = ? AND p.post_status <> 'DELETED'";

    private static final String EXISTS_BY_WRITER_ID =
            "SELECT EXISTS(SELECT 1 FROM post WHERE writer_id = ?)";

    @Override
    public Post add(Post post) {
        try (Connection conn = DataSourceFactory.getConnection()) {
            try (PreparedStatement ps = PreparedStatementProvider.prepare(conn, INSERT_SQL, true, false)) {

                ps.setLong(1, post.getWriter().getId());
                ps.setString(2, post.getContent());
                ps.setObject(3, post.getCreatedAt());
                ps.setString(4, post.getStatus().name());
                ps.executeUpdate();

                long postId = extractGeneratedId(ps);
                insertLabelLinks(conn, postId, post.getLabels());

                conn.commit();
                post.setId(postId);
                return post;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private long extractGeneratedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            throw new SQLException("INSERT не вернул сгенерённый ключ");
        }
    }

    private void insertLabelLinks(Connection conn, long postId, List<Label> labels) throws SQLException {
        try (PreparedStatement linkPs = PreparedStatementProvider.prepare(conn, INSERT_POST_LABEL, false, false)) {
            for (Label label : labels) {
                linkPs.setLong(1, postId);
                linkPs.setLong(2, label.getId());
                linkPs.addBatch();
            }
            linkPs.executeBatch();
        }
    }

    @Override
    public boolean update(Post entity) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, UPDATE_SQL)) {

            ps.setString(1, entity.getContent());
            ps.setObject(2, OffsetDateTime.now());
            ps.setString(3, entity.getStatus().name());
            ps.setLong(4, entity.getId());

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
    public Optional<Post> findById(Long id) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_BY_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                Post post = null;
                while (rs.next()) {
                    if (post == null) {
                        post = mapRow(rs);
                    }
                    long labelId = rs.getLong("label_id");
                    if (!rs.wasNull()) {
                        Label label = new Label(rs.getString("label_name"));
                        label.setId(labelId);
                        post.addLabel(label);
                    }
                }
                return Optional.ofNullable(post);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Post> findAll() {
        List<Post> posts = new ArrayList<>();
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Post post = mapRow(rs);
                post.getLabels().addAll(findLabelsByPostId(conn, post.getId()));
                posts.add(post);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return posts;
    }

    private Post mapRow(ResultSet rs) throws SQLException {
        Writer writer = new Writer(rs.getString("first_name"), rs.getString("last_name"));
        writer.setId(rs.getLong("writer_id"));

        Post post = new Post(writer, rs.getString("content"));
        post.setId(rs.getLong("id"));
        post.setStatus(PostStatus.valueOf(rs.getString("post_status")));
        post.setCreatedAt(rs.getObject("created", OffsetDateTime.class));
        post.setUpdatedAt(rs.getObject("updated", OffsetDateTime.class));
        return post;
    }

    private List<Label> findLabelsByPostId(Connection conn, long postId) throws SQLException {
        List<Label> labels = new ArrayList<>();
        try (PreparedStatement ps = PreparedStatementProvider.prepare(conn, SELECT_LABELS_BY_POST)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Label label = new Label(rs.getString("name"));
                    label.setId(rs.getLong("id"));
                    labels.add(label);
                }
            }
        }
        return labels;
    }

    @Override
    public boolean existsByWriterId(Long writerId) {
        try (Connection conn = DataSourceFactory.getConnection();
             PreparedStatement ps = PreparedStatementProvider.prepare(conn, EXISTS_BY_WRITER_ID)) {

            ps.setLong(1, writerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean(1);
                }
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
