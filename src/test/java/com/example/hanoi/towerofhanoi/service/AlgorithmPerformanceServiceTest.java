package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.database.DatabaseConnection;
import com.example.hanoi.towerofhanoi.model.AlgorithmPerformance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlgorithmPerformanceServiceTest {

    private AlgorithmPerformanceService algorithmPerformanceService;

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private DatabaseConnection mockDatabaseConnection;

    private AlgorithmPerformance testPerformance;
    private TestLogHandler testLogHandler;

    @BeforeEach
    void setUp() {
        algorithmPerformanceService = new AlgorithmPerformanceService();
        // Changed from 1500L to 1500.0 (double)
        testPerformance = new AlgorithmPerformance(
                "Recursive 3-Peg Algorithm", 3, 3, 7, 1500.0
        );

        // Setup logging capture
        testLogHandler = new TestLogHandler();
        Logger.getLogger(AlgorithmPerformanceService.class.getName()).addHandler(testLogHandler);
        Logger.getLogger(AlgorithmPerformanceService.class.getName()).setLevel(Level.ALL);
    }

    @Test
    void saveAlgorithmPerformance_Success() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify database interactions
            verify(mockPreparedStatement).setString(1, "Recursive 3-Peg Algorithm");
            verify(mockPreparedStatement).setInt(2, 3);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 7);
            // Changed from setLong to setDouble
            verify(mockPreparedStatement).setDouble(5, 1500.0);
            verify(mockPreparedStatement).executeUpdate();

            // Verify logging - updated log message format
            assertTrue(testLogHandler.hasLogContaining("Algorithm performance saved: Recursive 3-Peg Algorithm - 1500.000 ms"));
        }
    }

    @Test
    void saveAlgorithmPerformance_NullPerformance_LogsWarning() {
        algorithmPerformanceService.saveAlgorithmPerformance(null);

        // Verify warning log
        assertTrue(testLogHandler.hasLogContaining("Attempted to save null algorithm performance"));

        // Verify no database interaction
        verifyNoInteractions(mockDatabaseConnection, mockConnection, mockPreparedStatement);
    }

    @Test
    void saveAlgorithmPerformance_SQLException_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenThrow(new SQLException("Database error"));

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Database error"));

            // Verify database interactions still attempted
            verify(mockPreparedStatement).setString(1, "Recursive 3-Peg Algorithm");
            verify(mockPreparedStatement).setInt(2, 3);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 7);
            verify(mockPreparedStatement).setDouble(5, 1500.0);
            verify(mockPreparedStatement).executeUpdate();
        }
    }

    @Test
    void saveAlgorithmPerformance_ConnectionThrowsRuntimeException_LogsError() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenThrow(new RuntimeException("Connection failed"));

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance (connection issue): Connection failed"));
        }
    }

    @Test
    void saveAlgorithmPerformance_NullConnection_LogsError() {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(null);

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to get database connection"));

            // Verify no further database interaction
            verify(mockDatabaseConnection).getConnection();
            verifyNoMoreInteractions(mockDatabaseConnection);
            verifyNoInteractions(mockConnection, mockPreparedStatement);
        }
    }

    @Test
    void saveAlgorithmPerformance_PrepareStatementThrowsSQLException_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Prepare statement failed"));

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Prepare statement failed"));
        }
    }

    @Test
    void saveAlgorithmPerformance_SetStringThrowsSQLException_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doThrow(new SQLException("Set parameter failed")).when(mockPreparedStatement).setString(eq(1), anyString());

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Set parameter failed"));
        }
    }

    @Test
    void saveAlgorithmPerformance_SetIntThrowsSQLException_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doThrow(new SQLException("Set int failed")).when(mockPreparedStatement).setInt(eq(2), anyInt());

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Set int failed"));

            // Verify first parameter was set before the exception
            verify(mockPreparedStatement).setString(eq(1), eq("Recursive 3-Peg Algorithm"));
        }
    }

    @Test
    void saveAlgorithmPerformance_SetDoubleThrowsSQLException_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doThrow(new SQLException("Set double failed")).when(mockPreparedStatement).setDouble(eq(5), anyDouble());

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Set double failed"));

            // Verify all parameters were attempted before the exception
            verify(mockPreparedStatement).setString(eq(1), eq("Recursive 3-Peg Algorithm"));
            verify(mockPreparedStatement).setInt(eq(2), eq(3));
            verify(mockPreparedStatement).setInt(eq(3), eq(3));
            verify(mockPreparedStatement).setInt(eq(4), eq(7));
        }
    }

    @Test
    void saveAlgorithmPerformance_MinimumData() throws SQLException {
        // Changed from 0L to 0.0
        AlgorithmPerformance minPerformance = new AlgorithmPerformance("Min", 1, 3, 1, 0.0);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(minPerformance);

            verify(mockPreparedStatement).setString(1, "Min");
            verify(mockPreparedStatement).setInt(2, 1);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 1);
            // Changed from setLong to setDouble
            verify(mockPreparedStatement).setDouble(5, 0.0);
        }
    }

    @Test
    void saveAlgorithmPerformance_MaximumData() throws SQLException {
        // Changed from Long.MAX_VALUE to Double.MAX_VALUE
        AlgorithmPerformance maxPerformance = new AlgorithmPerformance(
                "A".repeat(100), 100, 4, 999999, Double.MAX_VALUE
        );

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(maxPerformance);

            verify(mockPreparedStatement).setString(1, "A".repeat(100));
            verify(mockPreparedStatement).setInt(2, 100);
            verify(mockPreparedStatement).setInt(3, 4);
            verify(mockPreparedStatement).setInt(4, 999999);
            // Changed from setLong to setDouble
            verify(mockPreparedStatement).setDouble(5, Double.MAX_VALUE);
        }
    }

    @Test
    void saveAlgorithmPerformance_WithZeroRowsUpdated() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(0);

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Should still log success even if 0 rows updated
            assertTrue(testLogHandler.hasLogContaining("Algorithm performance saved: Recursive 3-Peg Algorithm - 1500.000 ms"));
        }
    }

    @Test
    void saveAlgorithmPerformance_WithNegativeRowsUpdated() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(-1);

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Should still log success
            assertTrue(testLogHandler.hasLogContaining("Algorithm performance saved: Recursive 3-Peg Algorithm - 1500.000 ms"));
        }
    }

    @Test
    void saveAlgorithmPerformance_EmptyAlgorithmName() throws SQLException {
        AlgorithmPerformance emptyNamePerformance = new AlgorithmPerformance("", 3, 3, 7, 1500.0);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(emptyNamePerformance);

            verify(mockPreparedStatement).setString(1, "");
            verify(mockPreparedStatement).setDouble(5, 1500.0);
        }
    }

    @Test
    void saveAlgorithmPerformance_NullAlgorithmNameInObject() throws SQLException {
        AlgorithmPerformance performance = new AlgorithmPerformance();
        performance.setAlgorithmName(null);
        performance.setDiskCount(3);
        performance.setPegCount(3);
        performance.setMoveCount(7);
        performance.setExecutionTimeMs(1500.0);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(performance);

            verify(mockPreparedStatement).setString(1, null);
            verify(mockPreparedStatement).setDouble(5, 1500.0);
        }
    }

    @Test
    void algorithmPerformanceModelTest() {
        AlgorithmPerformance performance = new AlgorithmPerformance("Test", 3, 3, 7, 1000.5);
        assertEquals("Test", performance.getAlgorithmName());
        assertEquals(3, performance.getDiskCount());
        assertEquals(3, performance.getPegCount());
        assertEquals(7, performance.getMoveCount());
        assertEquals(1000.5, performance.getExecutionTimeMs(), 0.001);
        assertEquals(0, performance.getId());
        assertNull(performance.getTimestamp());

        performance.setId(1);
        performance.setTimestamp(LocalDateTime.now());
        performance.setAlgorithmName("Updated");
        performance.setDiskCount(4);
        performance.setPegCount(5);
        performance.setMoveCount(8);
        performance.setExecutionTimeMs(2000.75);

        assertEquals(1, performance.getId());
        assertNotNull(performance.getTimestamp());
        assertEquals("Updated", performance.getAlgorithmName());
        assertEquals(4, performance.getDiskCount());
        assertEquals(5, performance.getPegCount());
        assertEquals(8, performance.getMoveCount());
        assertEquals(2000.75, performance.getExecutionTimeMs(), 0.001);
    }

    @Test
    void algorithmPerformanceDefaultConstructorTest() {
        AlgorithmPerformance performance = new AlgorithmPerformance();
        assertNull(performance.getAlgorithmName());
        assertEquals(0, performance.getDiskCount());
        assertEquals(0, performance.getPegCount());
        assertEquals(0, performance.getMoveCount());
        assertEquals(0.0, performance.getExecutionTimeMs(), 0.001);
        assertNull(performance.getTimestamp());
        assertEquals(0, performance.getId());

        // Test parameterized constructor with decimal time
        AlgorithmPerformance paramPerformance = new AlgorithmPerformance("Test", 1, 2, 3, 4.567);
        assertEquals("Test", paramPerformance.getAlgorithmName());
        assertEquals(1, paramPerformance.getDiskCount());
        assertEquals(2, paramPerformance.getPegCount());
        assertEquals(3, paramPerformance.getMoveCount());
        assertEquals(4.567, paramPerformance.getExecutionTimeMs(), 0.001);
    }

    @Test
    void serviceInitializationTest() {
        AlgorithmPerformanceService newService = new AlgorithmPerformanceService();
        assertNotNull(newService);
    }

    @Test
    void saveAlgorithmPerformance_ConnectionClosedAfterGetting_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenThrow(new SQLException("Connection is closed"));

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Verify error log
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance: Connection is closed"));
        }
    }

    @Test
    void saveAlgorithmPerformance_WithUncheckedExceptionInExecuteUpdate_LogsError() throws SQLException {
        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenThrow(new RuntimeException("Unexpected error"));

            algorithmPerformanceService.saveAlgorithmPerformance(testPerformance);

            // Should be caught by generic Exception catch
            assertTrue(testLogHandler.hasLogContaining("Failed to save algorithm performance (connection issue): Unexpected error"));
        }
    }

    @Test
    void saveAlgorithmPerformance_WithNullInMiddleOfSettingParameters_ContinuesToLog() throws SQLException {
        AlgorithmPerformance performance = new AlgorithmPerformance(null, 3, 3, 7, 1500.0);

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(performance);

            verify(mockPreparedStatement).setString(1, null);
            verify(mockPreparedStatement).setInt(2, 3);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 7);
            verify(mockPreparedStatement).setDouble(5, 1500.0);
        }
    }

    @Test
    void saveAlgorithmPerformance_DecimalExecutionTime() throws SQLException {
        // Test with decimal execution time (e.g., 0.123 ms)
        AlgorithmPerformance decimalPerformance = new AlgorithmPerformance(
                "Recursive 3-Peg Algorithm", 5, 3, 31, 0.456
        );

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(decimalPerformance);

            verify(mockPreparedStatement).setString(1, "Recursive 3-Peg Algorithm");
            verify(mockPreparedStatement).setInt(2, 5);
            verify(mockPreparedStatement).setInt(3, 3);
            verify(mockPreparedStatement).setInt(4, 31);
            verify(mockPreparedStatement).setDouble(5, 0.456);

            // Check log format with 3 decimal places
            assertTrue(testLogHandler.hasLogContaining("Algorithm performance saved: Recursive 3-Peg Algorithm - 0.456 ms"));
        }
    }

    @Test
    void saveAlgorithmPerformance_VerySmallExecutionTime() throws SQLException {
        // Test with very small execution time
        AlgorithmPerformance smallTimePerformance = new AlgorithmPerformance(
                "Fast Algorithm", 5, 3, 31, 0.001
        );

        try (MockedStatic<DatabaseConnection> mockedStatic = mockStatic(DatabaseConnection.class)) {
            mockedStatic.when(DatabaseConnection::getInstance).thenReturn(mockDatabaseConnection);
            when(mockDatabaseConnection.getConnection()).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            algorithmPerformanceService.saveAlgorithmPerformance(smallTimePerformance);

            verify(mockPreparedStatement).setDouble(5, 0.001);
        }
    }

    // Helper class to capture log messages
    private static class TestLogHandler extends Handler {
        private String capturedLog = "";

        @Override
        public void publish(LogRecord record) {
            capturedLog += record.getLevel() + ": " + record.getMessage() + "\n";
        }

        @Override
        public void flush() {
            // Nothing to flush
        }

        @Override
        public void close() throws SecurityException {
            // Nothing to close
        }

        public boolean hasLogContaining(String text) {
            return capturedLog.contains(text);
        }

        public String getCapturedLog() {
            return capturedLog;
        }
    }
}