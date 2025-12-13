package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.database.DatabaseConnection;
import com.example.hanoi.towerofhanoi.model.PlayerScore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class PlayerScoreService {
    private static final Logger LOGGER = Logger.getLogger(PlayerScoreService.class.getName());

    public void savePlayerScore(PlayerScore score) {
        if (score == null) {
            throw new NullPointerException("PlayerScore cannot be null");
        }

        String sql = "INSERT INTO player_scores (player_name, disk_count, peg_count, " +
                "move_count, is_optimal, game_duration_ms) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, score.getPlayerName());
            pstmt.setInt(2, score.getDiskCount());
            pstmt.setInt(3, score.getPegCount());
            pstmt.setInt(4, score.getMoveCount());
            pstmt.setBoolean(5, score.isOptimal());
            pstmt.setLong(6, score.getGameDurationMs());

            pstmt.executeUpdate();
            LOGGER.info("Player score saved for: " + score.getPlayerName());

        } catch (SQLException e) {
            LOGGER.severe("Failed to save player score: " + e.getMessage());
            throw new RuntimeException("Failed to save player score", e);
        }
    }

    public List<PlayerScore> getTopScores(int limit) {
        List<PlayerScore> scores = new ArrayList<>();
        String sql = "SELECT * FROM player_scores ORDER BY move_count ASC, " +
                "game_duration_ms ASC LIMIT ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PlayerScore score = new PlayerScore();
                score.setId(rs.getInt("id"));
                score.setPlayerName(rs.getString("player_name"));
                score.setDiskCount(rs.getInt("disk_count"));
                score.setPegCount(rs.getInt("peg_count"));
                score.setMoveCount(rs.getInt("move_count"));
                score.setOptimal(rs.getBoolean("is_optimal"));

                // Handle null timestamp
                Timestamp timestamp = rs.getTimestamp("timestamp");
                if (timestamp != null) {
                    score.setTimestamp(timestamp.toLocalDateTime());
                }

                score.setGameDurationMs(rs.getLong("game_duration_ms"));

                scores.add(score);
            }

        } catch (SQLException e) {
            LOGGER.severe("Failed to fetch top scores: " + e.getMessage());
            throw new RuntimeException("Failed to fetch top scores", e);
        }

        return scores;
    }

    public List<PlayerScore> getPlayerScores(String playerName) {
        if (playerName == null) {
            throw new NullPointerException("playerName cannot be null");
        }

        List<PlayerScore> scores = new ArrayList<>();
        String sql = "SELECT * FROM player_scores WHERE player_name = ? " +
                "ORDER BY timestamp DESC";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, playerName);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PlayerScore score = new PlayerScore();
                score.setId(rs.getInt("id"));
                score.setPlayerName(rs.getString("player_name"));
                score.setDiskCount(rs.getInt("disk_count"));
                score.setPegCount(rs.getInt("peg_count"));
                score.setMoveCount(rs.getInt("move_count"));
                score.setOptimal(rs.getBoolean("is_optimal"));

                // Handle null timestamp
                Timestamp timestamp = rs.getTimestamp("timestamp");
                if (timestamp != null) {
                    score.setTimestamp(timestamp.toLocalDateTime());
                }

                score.setGameDurationMs(rs.getLong("game_duration_ms"));

                scores.add(score);
            }

        } catch (SQLException e) {
            LOGGER.severe("Failed to fetch player scores: " + e.getMessage());
            throw new RuntimeException("Failed to fetch player scores", e);
        }

        return scores;
    }

    public void clearAllScores() {
        String sql = "DELETE FROM player_scores";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            int rowsDeleted = stmt.executeUpdate(sql);
            LOGGER.info("Cleared " + rowsDeleted + " player scores");

        } catch (SQLException e) {
            LOGGER.severe("Failed to clear scores: " + e.getMessage());
            throw new RuntimeException("Failed to clear scores", e);
        }
    }
}