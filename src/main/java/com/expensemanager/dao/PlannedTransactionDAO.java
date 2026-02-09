package com.expensemanager.dao;

import com.expensemanager.db.DatabaseConnection;
import com.expensemanager.model.PlannedTransaction;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PlannedTransactionDAO {

    public void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS planned_transactions (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "amount BIGINT NOT NULL, " +
                "type VARCHAR(10) NOT NULL, " +
                "category_id VARCHAR(36), " +
                "note TEXT, " +
                "month_key VARCHAR(7) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);

            // Add indexes for performance optimization
            createIndex(stmt, "idx_planned_month", "CREATE INDEX idx_planned_month ON planned_transactions(month_key)");
            createIndex(stmt, "idx_planned_category",
                    "CREATE INDEX idx_planned_category ON planned_transactions(category_id)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createIndex(Statement stmt, String indexName, String sql) {
        try {
            stmt.execute(sql);
        } catch (SQLException e) {
            // Ignore "Duplicate key name" error (MySQL error 1061) or "Index already
            // exists"
            if (e.getErrorCode() != 1061) {
                System.out.println("Notice: Index " + indexName + " creation skipped or failed: " + e.getMessage());
            }
        }
    }

    public void save(PlannedTransaction pt) throws SQLException {
        String sql = "INSERT INTO planned_transactions (id, amount, type, category_id, note, month_key, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pt.getId());
            pstmt.setLong(2, pt.getAmount());
            pstmt.setString(3, pt.getType());
            pstmt.setString(4, pt.getCategoryId());
            pstmt.setString(5, pt.getNote());
            pstmt.setString(6, pt.getMonthKey());
            pstmt.setTimestamp(7,
                    pt.getCreatedAt() != null ? Timestamp.from(pt.getCreatedAt()) : Timestamp.from(Instant.now()));
            pstmt.setTimestamp(8,
                    pt.getUpdatedAt() != null ? Timestamp.from(pt.getUpdatedAt()) : Timestamp.from(Instant.now()));
            pstmt.executeUpdate();
        }
    }

    public void update(PlannedTransaction pt) throws SQLException {
        String sql = "UPDATE planned_transactions SET amount=?, type=?, category_id=?, note=?, month_key=?, updated_at=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, pt.getAmount());
            pstmt.setString(2, pt.getType());
            pstmt.setString(3, pt.getCategoryId());
            pstmt.setString(4, pt.getNote());
            pstmt.setString(5, pt.getMonthKey());
            pstmt.setTimestamp(6, Timestamp.from(Instant.now()));
            pstmt.setString(7, pt.getId());
            pstmt.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM planned_transactions WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<PlannedTransaction> findByMonth(String monthKey) throws SQLException {
        List<PlannedTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM planned_transactions WHERE month_key = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, monthKey);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPlannedTransaction(rs));
                }
            }
        }
        return list;
    }

    private PlannedTransaction mapResultSetToPlannedTransaction(ResultSet rs) throws SQLException {
        PlannedTransaction pt = new PlannedTransaction();
        pt.setId(rs.getString("id"));
        pt.setAmount(rs.getLong("amount"));
        pt.setType(rs.getString("type"));
        pt.setCategoryId(rs.getString("category_id"));
        pt.setNote(rs.getString("note"));
        pt.setMonthKey(rs.getString("month_key"));
        pt.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        pt.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());
        return pt;
    }
}
