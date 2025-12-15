package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.database.DatabaseConnection;
import com.example.hanoi.towerofhanoi.model.PlayerScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerScoreServiceTest {

    private PlayerScoreService playerScoreService;

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private Statement mockStatement;

    @Mock
    private ResultSet mockResultSet;

    @Mock
    private DatabaseConnection mockDatabaseConnection;

    private PlayerScore testScore;

    @BeforeEach
    void setUp() {
        playerScoreService = new PlayerScoreService();
        testScore = new PlayerScore("TestPlayer", 3, 3, 7, true, 1500L);
    }

    @Test
    void savePlayerScore_Success() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(testScore));

            verify(mockPreparedStatement).setString(1, "TestPlayer");
            verify(mockPreparedStatement).setInt(2, 3);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 7);
            verify(mockPreparedStatement).setBoolean(5, true);
            verify(mockPreparedStatement).setLong(6, 1500L);
            verify(mockPreparedStatement).executeUpdate();
        }
    }

    @Test
    void savePlayerScore_SQLException_DoesNotThrow() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenThrow(new SQLException("Database error"));

            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(testScore));
        }
    }

    @Test
    void savePlayerScore_NullScore_DoesNotThrow() {
        // Should not throw NullPointerException, just log warning
        assertDoesNotThrow(() -> playerScoreService.savePlayerScore(null));
    }

    @Test
    void getTopScores_Success() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, true, false);
            when(mockResultSet.getInt("id")).thenReturn(1, 2);
            when(mockResultSet.getString("player_name")).thenReturn("Player1", "Player2");
            when(mockResultSet.getInt("disk_count")).thenReturn(3, 4);
            when(mockResultSet.getInt("peg_count")).thenReturn(3, 3);
            when(mockResultSet.getInt("move_count")).thenReturn(7, 15);
            when(mockResultSet.getBoolean("is_optimal")).thenReturn(true, false);
            when(mockResultSet.getTimestamp("timestamp")).thenReturn(
                    Timestamp.valueOf(LocalDateTime.now()),
                    Timestamp.valueOf(LocalDateTime.now().minusHours(1))
            );
            when(mockResultSet.getLong("game_duration_ms")).thenReturn(1500L, 3000L);

            List<PlayerScore> scores = playerScoreService.getTopScores(10);

            assertNotNull(scores);
            assertEquals(2, scores.size());

            PlayerScore score1 = scores.get(0);
            assertEquals(1, score1.getId());
            assertEquals("Player1", score1.getPlayerName());
            assertEquals(3, score1.getDiskCount());
            assertEquals(3, score1.getPegCount());
            assertEquals(7, score1.getMoveCount());
            assertTrue(score1.isOptimal());
            assertEquals(1500L, score1.getGameDurationMs());

            PlayerScore score2 = scores.get(1);
            assertEquals(2, score2.getId());
            assertEquals("Player2", score2.getPlayerName());
            assertEquals(4, score2.getDiskCount());
            assertEquals(3, score2.getPegCount());
            assertEquals(15, score2.getMoveCount());
            assertFalse(score2.isOptimal());
            assertEquals(3000L, score2.getGameDurationMs());

            verify(mockPreparedStatement).setInt(1, 10);
            verify(mockPreparedStatement).executeQuery();
        }
    }

    @Test
    void getTopScores_EmptyResultSet() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            List<PlayerScore> scores = playerScoreService.getTopScores(5);

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
            verify(mockPreparedStatement).setInt(1, 5);
        }
    }

    @Test
    void getTopScores_SQLException_ReturnsEmptyList() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("Query failed"));

            List<PlayerScore> scores = playerScoreService.getTopScores(10);

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
        }
    }

    @Test
    void getTopScores_NegativeLimit_HandlesGracefully() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            List<PlayerScore> scores = playerScoreService.getTopScores(-5);

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
            verify(mockPreparedStatement).setInt(1, -5);
        }
    }

    @Test
    void getTopScores_ZeroLimit_ReturnsEmptyList() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            List<PlayerScore> scores = playerScoreService.getTopScores(0);

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
            verify(mockPreparedStatement).setInt(1, 0);
        }
    }

    @Test
    void getPlayerScores_Success() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, false);
            when(mockResultSet.getInt("id")).thenReturn(1);
            when(mockResultSet.getString("player_name")).thenReturn("TestPlayer");
            when(mockResultSet.getInt("disk_count")).thenReturn(3);
            when(mockResultSet.getInt("peg_count")).thenReturn(3);
            when(mockResultSet.getInt("move_count")).thenReturn(7);
            when(mockResultSet.getBoolean("is_optimal")).thenReturn(true);
            when(mockResultSet.getTimestamp("timestamp")).thenReturn(
                    Timestamp.valueOf(LocalDateTime.now())
            );
            when(mockResultSet.getLong("game_duration_ms")).thenReturn(1500L);

            List<PlayerScore> scores = playerScoreService.getPlayerScores("TestPlayer");

            assertNotNull(scores);
            assertEquals(1, scores.size());

            PlayerScore score = scores.get(0);
            assertEquals(1, score.getId());
            assertEquals("TestPlayer", score.getPlayerName());
            assertEquals(3, score.getDiskCount());
            assertEquals(3, score.getPegCount());
            assertEquals(7, score.getMoveCount());
            assertTrue(score.isOptimal());
            assertEquals(1500L, score.getGameDurationMs());

            verify(mockPreparedStatement).setString(1, "TestPlayer");
        }
    }

    @Test
    void getPlayerScores_PlayerNotFound_ReturnsEmptyList() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            List<PlayerScore> scores = playerScoreService.getPlayerScores("NonExistentPlayer");

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
            verify(mockPreparedStatement).setString(1, "NonExistentPlayer");
        }
    }

    @Test
    void getPlayerScores_NullPlayerName_ReturnsEmptyList() {
        List<PlayerScore> scores = playerScoreService.getPlayerScores(null);
        assertNotNull(scores);
        assertTrue(scores.isEmpty());
    }

    @Test
    void getPlayerScores_EmptyPlayerName_ReturnsEmptyList() {
        List<PlayerScore> scores = playerScoreService.getPlayerScores("");
        assertNotNull(scores);
        assertTrue(scores.isEmpty());
        // Should not interact with database when player name is empty
        verifyNoInteractions(mockDatabaseConnection, mockConnection, mockPreparedStatement);
    }

    @Test
    void getPlayerScores_SQLException_ReturnsEmptyList() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("Query failed"));

            List<PlayerScore> scores = playerScoreService.getPlayerScores("TestPlayer");

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
        }
    }

    @Test
    void getPlayerScores_MultipleScores_ReturnsInOrder() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, true, true, false);
            when(mockResultSet.getInt("id")).thenReturn(3, 2, 1);
            when(mockResultSet.getString("player_name")).thenReturn("SamePlayer", "SamePlayer", "SamePlayer");
            when(mockResultSet.getInt("disk_count")).thenReturn(3, 3, 3);
            when(mockResultSet.getInt("peg_count")).thenReturn(3, 3, 3);
            when(mockResultSet.getInt("move_count")).thenReturn(7, 7, 7);
            when(mockResultSet.getBoolean("is_optimal")).thenReturn(true, true, true);
            when(mockResultSet.getTimestamp("timestamp")).thenReturn(
                    Timestamp.valueOf(LocalDateTime.now()),
                    Timestamp.valueOf(LocalDateTime.now().minusHours(1)),
                    Timestamp.valueOf(LocalDateTime.now().minusHours(2))
            );
            when(mockResultSet.getLong("game_duration_ms")).thenReturn(1500L, 2000L, 2500L);

            List<PlayerScore> scores = playerScoreService.getPlayerScores("SamePlayer");

            assertEquals(3, scores.size());
            assertEquals(3, scores.get(0).getId());
            assertEquals(2, scores.get(1).getId());
            assertEquals(1, scores.get(2).getId());
        }
    }

    @Test
    void clearAllScores_Success() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeUpdate(anyString())).thenReturn(5);

            assertDoesNotThrow(() -> playerScoreService.clearAllScores());

            verify(mockStatement).executeUpdate("DELETE FROM player_scores");
        }
    }

    @Test
    void clearAllScores_NoRowsDeleted() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeUpdate(anyString())).thenReturn(0);

            assertDoesNotThrow(() -> playerScoreService.clearAllScores());

            verify(mockStatement).executeUpdate("DELETE FROM player_scores");
        }
    }

    @Test
    void clearAllScores_SQLException_DoesNotThrow() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeUpdate(anyString())).thenThrow(new SQLException("Delete failed"));

            assertDoesNotThrow(() -> playerScoreService.clearAllScores());
        }
    }

    @Test
    void clearAllScores_ConnectionClosedBeforeExecute() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.createStatement()).thenThrow(new SQLException("Connection closed"));

            assertDoesNotThrow(() -> playerScoreService.clearAllScores());
        }
    }

    @Test
    void getTopScores_NullTimestampInDatabase() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, false);
            when(mockResultSet.getInt("id")).thenReturn(1);
            when(mockResultSet.getString("player_name")).thenReturn("Player1");
            when(mockResultSet.getInt("disk_count")).thenReturn(3);
            when(mockResultSet.getInt("peg_count")).thenReturn(3);
            when(mockResultSet.getInt("move_count")).thenReturn(7);
            when(mockResultSet.getBoolean("is_optimal")).thenReturn(true);
            when(mockResultSet.getTimestamp("timestamp")).thenReturn(null);
            when(mockResultSet.getLong("game_duration_ms")).thenReturn(1500L);

            List<PlayerScore> scores = playerScoreService.getTopScores(10);

            assertNotNull(scores);
            assertEquals(1, scores.size());
            PlayerScore score = scores.get(0);
            assertNull(score.getTimestamp());
        }
    }

    @Test
    void playerScoreModelTest() {
        PlayerScore score = new PlayerScore("Test", 3, 3, 7, true, 1000L);
        assertEquals("Test", score.getPlayerName());
        assertEquals(3, score.getDiskCount());
        assertEquals(3, score.getPegCount());
        assertEquals(7, score.getMoveCount());
        assertTrue(score.isOptimal());
        assertEquals(1000L, score.getGameDurationMs());
        assertEquals(0, score.getId());
        assertNull(score.getTimestamp());

        score.setId(1);
        score.setTimestamp(LocalDateTime.now());
        assertEquals(1, score.getId());
        assertNotNull(score.getTimestamp());
    }

    @Test
    void playerScoreDefaultConstructorTest() {
        PlayerScore score = new PlayerScore();
        assertNull(score.getPlayerName());
        assertEquals(0, score.getDiskCount());
        assertEquals(0, score.getPegCount());
        assertEquals(0, score.getMoveCount());
        assertFalse(score.isOptimal());
        assertEquals(0, score.getGameDurationMs());
        assertNull(score.getTimestamp());
        assertEquals(0, score.getId());
    }

    @Test
    void savePlayerScore_MinimumData() throws SQLException {
        PlayerScore minScore = new PlayerScore("Min", 1, 3, 1, false, 0L);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(minScore));

            verify(mockPreparedStatement).setString(1, "Min");
            verify(mockPreparedStatement).setInt(2, 1);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 1);
            verify(mockPreparedStatement).setBoolean(5, false);
            verify(mockPreparedStatement).setLong(6, 0L);
        }
    }

    @Test
    void getTopScores_LargeLimit() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            List<PlayerScore> scores = playerScoreService.getTopScores(1000);

            assertNotNull(scores);
            assertTrue(scores.isEmpty());
            verify(mockPreparedStatement).setInt(1, 1000);
        }
    }

    @Test
    void savePlayerScore_MaximumData() throws SQLException {
        PlayerScore maxScore = new PlayerScore("A".repeat(100), 100, 4, 999999, true, Long.MAX_VALUE);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(maxScore));

            verify(mockPreparedStatement).setString(1, "A".repeat(100));
            verify(mockPreparedStatement).setInt(2, 100);
            verify(mockPreparedStatement).setInt(3, 4);
            verify(mockPreparedStatement).setInt(4, 999999);
            verify(mockPreparedStatement).setBoolean(5, true);
            verify(mockPreparedStatement).setLong(6, Long.MAX_VALUE);
        }
    }

    @Test
    void databaseConnectionThrowsException() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenThrow(new RuntimeException("Connection failed"));
            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(testScore));
        }
    }

    @Test
    void serviceInitializationTest() {
        PlayerScoreService newService = new PlayerScoreService();
        assertNotNull(newService);
    }

    @Test
    void getPlayerScores_BlankPlayerName() {
        List<PlayerScore> scores = playerScoreService.getPlayerScores("   ");
        assertNotNull(scores);
        assertTrue(scores.isEmpty());
        verifyNoInteractions(mockDatabaseConnection, mockConnection, mockPreparedStatement);
    }

    @Test
    void getTopScores_ConnectionThrowsException() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenThrow(new RuntimeException("Connection failed"));
            List<PlayerScore> scores = playerScoreService.getTopScores(10);
            assertNotNull(scores);
            assertTrue(scores.isEmpty());
        }
    }

    @Test
    void savePlayerScore_ConnectionThrowsException() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenThrow(new RuntimeException("Connection failed"));
            assertDoesNotThrow(() -> playerScoreService.savePlayerScore(testScore));
        }
    }

    @Test
    void clearAllScores_ConnectionThrowsException() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenThrow(new RuntimeException("Connection failed"));
            assertDoesNotThrow(() -> playerScoreService.clearAllScores());
        }
    }
}