package dao;

import exception.DataAccessException;
import model.Criterion;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Reads predefined evaluation criteria and weightages from the database.
 */
public class CriterionDAO {

    /**
     * Returns all scoring criteria ordered by criterion ID.
     */
    public ArrayList<Criterion> findAll() {
        String sql = "SELECT criterion_id, name, max_marks, weight FROM criterion ORDER BY criterion_id";
        ArrayList<Criterion> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Criterion(
                        rs.getInt("criterion_id"),
                        rs.getString("name"),
                        rs.getInt("max_marks"),
                        rs.getDouble("weight")));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load criteria.", ex);
        }
    }
}
