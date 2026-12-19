package dao;

import exception.DataAccessException;
import model.Evaluator;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Handles JDBC persistence for evaluator profiles.
 */
public class EvaluatorDAO {

    /**
     * Loads all evaluators sorted by evaluator ID.
     */
    public ArrayList<Evaluator> findAll() {
        String sql = "SELECT evaluator_id, name, department FROM evaluator ORDER BY evaluator_id";
        ArrayList<Evaluator> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Evaluator(
                        rs.getString("evaluator_id"),
                        rs.getString("name"),
                        rs.getString("department")));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load evaluators.", ex);
        }
    }

    /**
     * Finds a single evaluator by ID.
     */
    public Optional<Evaluator> findById(String evaluatorId) {
        String sql = "SELECT evaluator_id, name, department FROM evaluator WHERE evaluator_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evaluatorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Evaluator(
                            rs.getString("evaluator_id"),
                            rs.getString("name"),
                            rs.getString("department")));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to look up evaluator: " + evaluatorId, ex);
        }
    }

    /**
     * Checks whether an evaluator ID already exists.
     */
    public boolean existsById(String evaluatorId) {
        String sql = "SELECT 1 FROM evaluator WHERE evaluator_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evaluatorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check evaluator existence.", ex);
        }
    }

    /**
     * Inserts a new evaluator record into the database.
     */
    public void insert(Evaluator evaluator) {
        String sql = "INSERT INTO evaluator (evaluator_id, name, department) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evaluator.getEvaluatorId());
            ps.setString(2, evaluator.getName());
            ps.setString(3, evaluator.getDepartment());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to insert evaluator.", ex);
        }
    }
}
