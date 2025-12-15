package com.example.hanoi.towerofhanoi.database;

import java.sql.Connection;
import java.sql.Statement;
import java.util.logging.Logger;

public class DatabaseSetup {
    private static final Logger LOGGER = Logger.getLogger(DatabaseSetup.class.getName());

    public static void initializeDatabase() {
        String createPlayerScoresTable = """
            CREATE TABLE IF NOT EXISTS player_scores (
                id INT AUTO_INCREMENT PRIMARY KEY,
                player_name VARCHAR(100) NOT NULL,
                disk_count INT NOT NULL,
                peg_count INT NOT NULL,
                move_count INT NOT NULL,
                is_optimal BOOLEAN DEFAULT FALSE,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                game_duration_ms BIGINT,
                INDEX idx_player (player_name),
                INDEX idx_timestamp (timestamp)
            )
            """;

        String createAlgorithmPerformanceTable = """
            CREATE TABLE IF NOT EXISTS algorithm_performance (
                id INT AUTO_INCREMENT PRIMARY KEY,
                algorithm_name VARCHAR(100) NOT NULL,
                disk_count INT NOT NULL,
                peg_count INT NOT NULL,
                move_count INT NOT NULL,
                execution_time_ms DOUBLE NOT NULL,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createPlayerScoresTable);
            stmt.execute(createAlgorithmPerformanceTable);

            LOGGER.info("player_scores table created/verified");

            LOGGER.info("Database initialized successfully");

        } catch (Exception e) {
            LOGGER.severe("Failed to initialize database: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }
}