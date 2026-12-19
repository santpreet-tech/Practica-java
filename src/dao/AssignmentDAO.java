package dao;

import exception.DataAccessException;
import model.Assignment;
import model.Status;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Handles JDBC persistence for poster-to-evaluator assignments.
 */
public class AssignmentDAO {

    /**
     * Returns all assignments ordered by assignment ID.
     */
    public ArrayList<Assignment> findAll() {
        String sql = "SELECT assignment_id, submission_id, evaluator_id, status "
                + "FROM assignment ORDER BY assignment_id";
        ArrayList<Assignment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load assignments.", ex);
        }
    }

    /**
     * Finds one assignment by its generated primary key.
     */
    public Optional<Assignment> findById(int assignmentId) {
        String sql = "SELECT assignment_id, submission_id, evaluator_id, status "
                + "FROM assignment WHERE assignment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to look up assignment #" + assignmentId, ex);
        }
    }

    /**
     * Inserts a new assignment with status PENDING and returns its generated ID.
     */
    public int insert(Assignment assignment) {
        String sql = "INSERT INTO assignment (submission_id, evaluator_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, assignment.getSubmissionId());
            ps.setString(2, assignment.getEvaluatorId());
            ps.setString(3, assignment.getStatus().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    assignment.setAssignmentId(generatedId);
                    return generatedId;
                }
            }
            throw new DataAccessException("Assignment inserted but no generated key was returned.",
                    new SQLException("Missing generated key"));
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create assignment.", ex);
        }
    }

    private Assignment mapRow(ResultSet rs) throws SQLException {
        return new Assignment(
                rs.getInt("assignment_id"),
                rs.getString("submission_id"),
                rs.getString("evaluator_id"),
                Status.fromString(rs.getString("status")));
    }
}
