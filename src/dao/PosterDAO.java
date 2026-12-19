package dao;

import exception.DataAccessException;
import model.Author;
import model.Poster;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Handles JDBC persistence for research posters and their student authors.
 */
public class PosterDAO {

    /**
     * Loads all posters along with their ordered authors from the database.
     */
    public ArrayList<Poster> findAll() {
        String sql = "SELECT p.submission_id, p.title, p.category, "
                + "a.author_id, a.name AS author_name, a.roll_no "
                + "FROM poster p "
                + "LEFT JOIN author a ON p.submission_id = a.submission_id "
                + "ORDER BY p.submission_id, a.author_id";
        Map<String, Poster> posterMap = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("submission_id");
                Poster poster = posterMap.computeIfAbsent(id, key -> {
                    try {
                        return new Poster(
                                key,
                                rs.getString("title"),
                                rs.getString("category"));
                    } catch (SQLException ex) {
                        throw new DataAccessException("Failed to read poster row.", ex);
                    }
                });
                int authorId = rs.getInt("author_id");
                if (!rs.wasNull()) {
                    poster.addAuthor(new Author(
                            authorId,
                            id,
                            rs.getString("author_name"),
                            rs.getString("roll_no")));
                }
            }
            return new ArrayList<>(posterMap.values());
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load posters.", ex);
        }
    }

    /**
     * Finds a single poster and its authors by submission ID.
     */
    public Optional<Poster> findById(String submissionId) {
        String sql = "SELECT p.submission_id, p.title, p.category, "
                + "a.author_id, a.name AS author_name, a.roll_no "
                + "FROM poster p "
                + "LEFT JOIN author a ON p.submission_id = a.submission_id "
                + "WHERE p.submission_id = ? "
                + "ORDER BY a.author_id";
        Poster poster = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (poster == null) {
                        poster = new Poster(
                                rs.getString("submission_id"),
                                rs.getString("title"),
                                rs.getString("category"));
                    }
                    int authorId = rs.getInt("author_id");
                    if (!rs.wasNull()) {
                        poster.addAuthor(new Author(
                                authorId,
                                submissionId,
                                rs.getString("author_name"),
                                rs.getString("roll_no")));
                    }
                }
            }
            return Optional.ofNullable(poster);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to look up poster: " + submissionId, ex);
        }
    }

    /**
     * Checks whether a poster with the given submission ID already exists.
     */
    public boolean existsById(String submissionId) {
        String sql = "SELECT 1 FROM poster WHERE submission_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check poster existence.", ex);
        }
    }

    /**
     * Inserts a poster and all of its authors inside a single JDBC transaction.
     */
    public void insertWithAuthors(Poster poster) {
        String insertPosterSql = "INSERT INTO poster (submission_id, title, category) VALUES (?, ?, ?)";
        String insertAuthorSql = "INSERT INTO author (submission_id, name, roll_no) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psPoster = conn.prepareStatement(insertPosterSql);
                 PreparedStatement psAuthor = conn.prepareStatement(
                         insertAuthorSql, Statement.RETURN_GENERATED_KEYS)) {

                psPoster.setString(1, poster.getSubmissionId());
                psPoster.setString(2, poster.getTitle());
                psPoster.setString(3, poster.getCategory());
                psPoster.executeUpdate();

                for (Author author : poster.getAuthors()) {
                    author.setSubmissionId(poster.getSubmissionId());
                    psAuthor.setString(1, poster.getSubmissionId());
                    psAuthor.setString(2, author.getName());
                    psAuthor.setString(3, author.getRollNo());
                    psAuthor.addBatch();
                }
                psAuthor.executeBatch();

                try (ResultSet keys = psAuthor.getGeneratedKeys()) {
                    int index = 0;
                    while (keys.next() && index < poster.getAuthors().size()) {
                        poster.getAuthors().get(index).setAuthorId(keys.getInt(1));
                        index++;
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save poster and authors.", ex);
        }
    }
}
