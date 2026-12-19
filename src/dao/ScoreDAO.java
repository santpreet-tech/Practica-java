package dao;

import exception.DataAccessException;
import model.Score;
import model.Status;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles JDBC reads and transactional batch writes for criterion scores.
 */
public class ScoreDAO {

    /**
     * Loads all recorded scores across all assignments.
     */
    public ArrayList<Score> findAll() {
        String sql = "SELECT assignment_id, criterion_id, marks FROM score ORDER BY assignment_id, criterion_id";
        ArrayList<Score> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Score(
                        rs.getInt("assignment_id"),
                        rs.getInt("criterion_id"),
                        rs.getDouble("marks")));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load scores.", ex);
        }
    }

    /**
     * Loads all criterion scores for a single assignment.
     */
    public ArrayList<Score> findByAssignmentId(int assignmentId) {
        String sql = "SELECT assignment_id, criterion_id, marks FROM score "
                + "WHERE assignment_id = ? ORDER BY criterion_id";
        ArrayList<Score> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Score(
                            rs.getInt("assignment_id"),
                            rs.getInt("criterion_id"),
                            rs.getDouble("marks")));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load scores for assignment #" + assignmentId, ex);
        }
    }

    /**
     * Batch-inserts all criterion scores and marks the assignment DONE in one transaction.
     */
    public void saveScoresAndMarkDone(int assignmentId, List<Score> scores) {
        String insertScoreSql = "INSERT INTO score (assignment_id, criterion_id, marks) VALUES (?, ?, ?)";
        String updateStatusSql = "UPDATE assignment SET status = ? WHERE assignment_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psScore = conn.prepareStatement(insertScoreSql);
                 PreparedStatement psStatus = conn.prepareStatement(updateStatusSql)) {

                for (Score score : scores) {
                    psScore.setInt(1, assignmentId);
                    psScore.setInt(2, score.getCriterionId());
                    psScore.setDouble(3, score.getMarks());
                    psScore.addBatch();
                }
                psScore.executeBatch();

                psStatus.setString(1, Status.DONE.name());
                psStatus.setInt(2, assignmentId);
                psStatus.executeUpdate();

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
            throw new DataAccessException("Failed to save scores for assignment #" + assignmentId, ex);
        }
    }
}
