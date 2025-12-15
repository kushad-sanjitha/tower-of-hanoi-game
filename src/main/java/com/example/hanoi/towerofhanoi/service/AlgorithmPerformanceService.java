package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.database.DatabaseConnection;
import com.example.hanoi.towerofhanoi.model.AlgorithmPerformance;

import java.sql.*;
import java.util.logging.Logger;

public class AlgorithmPerformanceService {
    private static final Logger LOGGER = Logger.getLogger(AlgorithmPerformanceService.class.getName());

    public void saveAlgorithmPerformance(AlgorithmPerformance performance) {
        if (performance == null) {
            LOGGER.warning("Attempted to save null algorithm performance");
            return;
        }

        String sql = "INSERT INTO algorithm_performance (algorithm_name, disk_count, " +
                "peg_count, move_count, execution_time_ms) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null) {
                LOGGER.severe("Failed to get database connection");
                return;
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, performance.getAlgorithmName());
                pstmt.setInt(2, performance.getDiskCount());
                pstmt.setInt(3, performance.getPegCount());
                pstmt.setInt(4, performance.getMoveCount());
                pstmt.setDouble(5, performance.getExecutionTimeMs());

                pstmt.executeUpdate();
                LOGGER.info(String.format("Algorithm performance saved: %s - %.3f ms", performance.getAlgorithmName(), performance.getExecutionTimeMs()));
            }
        } catch (SQLException e) {
            LOGGER.severe("Failed to save algorithm performance: " + e.getMessage());
        } catch (Exception e) {
            LOGGER.severe("Failed to save algorithm performance (connection issue): " + e.getMessage());
        }
    }
}