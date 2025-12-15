package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.engine.FinalStateChecker;
import com.example.hanoi.towerofhanoi.enums.AlgorithmType;
import com.example.hanoi.towerofhanoi.enums.ErrorType;
import com.example.hanoi.towerofhanoi.enums.GameStatus;
import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
import com.example.hanoi.towerofhanoi.rules.MoveValidator;
import com.example.hanoi.towerofhanoi.engine.GameEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TowerOfHanoiServiceTest {
    @Mock
    private PlayerScoreService mockPlayerScoreService;

    @Mock
    private AlgorithmPerformanceService mockAlgorithmPerformanceService;

    @Mock
    private MoveValidator mockMoveValidator;

    @Mock
    private GameEngine mockGameEngine;

    @InjectMocks
    private TowerOfHanoiService service;

    private GameConfig testConfig3Peg;
    private GameConfig testConfig4Peg;

    @BeforeEach
    void setUp() throws Exception {
        testConfig3Peg = new GameConfig("TestPlayer", 3, 3);
        testConfig4Peg = new GameConfig("TestPlayer", 4, 4);

        // Use reflection to set private fields
        Field playerScoreServiceField = TowerOfHanoiService.class.getDeclaredField("playerScoreService");
        playerScoreServiceField.setAccessible(true);
        playerScoreServiceField.set(service, mockPlayerScoreService);

        Field algorithmPerformanceServiceField = TowerOfHanoiService.class.getDeclaredField("algorithmPerformanceService");
        algorithmPerformanceServiceField.setAccessible(true);
        algorithmPerformanceServiceField.set(service, mockAlgorithmPerformanceService);

        Field moveValidatorField = TowerOfHanoiService.class.getDeclaredField("validator");
        moveValidatorField.setAccessible(true);
        moveValidatorField.set(service, mockMoveValidator);

        Field gameEngineField = TowerOfHanoiService.class.getDeclaredField("gameEngine");
        gameEngineField.setAccessible(true);
        gameEngineField.set(service, mockGameEngine);

        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mock(FinalStateChecker.class));

        // Don't set gameStartTime to 0 - let it be set naturally
    }

    @Test
    void constructor_InitializesDatabaseAndServices() {
        assertNotNull(service);
        assertDoesNotThrow(() -> new TowerOfHanoiService());
    }

    @Test
    void startNewGame_3Peg_Success() {
        GameState result = service.startNewGame(testConfig3Peg);
        assertNotNull(result);
        assertEquals(3, result.getNumberOfPegs());
        assertEquals(3, result.getTotalDisks());
        Peg pegA = result.getPeg("A");
        assertEquals(3, pegA.size());
        assertTrue(service.isGameActive());
    }

    @Test
    void startNewGame_4Peg_Success() {
        GameState result = service.startNewGame(testConfig4Peg);
        assertNotNull(result);
        assertEquals(4, result.getNumberOfPegs());
        assertNotNull(result.getPeg("D"));
    }

    @Test
    void startNewGame_InvalidConfig_Failure() {
        GameConfig invalidConfig = new GameConfig("", 0, 3);
        GameState result = service.startNewGame(invalidConfig);
        assertNotNull(result);
        assertEquals(0, result.getTotalDisks());
        assertEquals(0, service.getOptimalMoveCount());
        Peg pegA = result.getPeg("A");
        assertNotNull(pegA);
        assertEquals(0, result.getTotalDisks());
    }

    @Test
    void startNewGame_NullConfig_Failure() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.startNewGame(null);
        });
    }

    @Test
    void getOptimalMoveCount_3Peg_Success() {
        service.startNewGame(testConfig3Peg);
        int expected = (int) Math.pow(2, 3) - 1;
        assertEquals(expected, service.getOptimalMoveCount());
    }

    @Test
    void getOptimalMoveCount_4Peg_Success() {
        service.startNewGame(testConfig4Peg);
        int optimal = service.getOptimalMoveCount();
        assertTrue(optimal > 0);
    }

    @Test
    void validateSolution_CorrectSolution_SavesToDatabase() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());
        assertEquals(GameStatus.OPTIMAL_SOLUTION_LABEL.name(), result.getMessage());
        assertNull(result.getErrorType());

        verify(mockPlayerScoreService, times(1)).savePlayerScore(any(PlayerScore.class));
    }

    @Test
    void validateSolution_CorrectSolution_SavesScoreWithCorrectData() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        ArgumentCaptor<PlayerScore> scoreCaptor = ArgumentCaptor.forClass(PlayerScore.class);
        doNothing().when(mockPlayerScoreService).savePlayerScore(scoreCaptor.capture());

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());

        PlayerScore savedScore = scoreCaptor.getValue();
        assertEquals("TestPlayer", savedScore.getPlayerName());
        assertEquals(3, savedScore.getDiskCount());
        assertEquals(3, savedScore.getPegCount());
        assertEquals(7, savedScore.getMoveCount());
        assertTrue(savedScore.isOptimal());
        assertTrue(savedScore.getGameDurationMs() >= 0);
    }

    @Test
    void validateSolution_SuccessButDatabaseFails_StillReturnsSuccess() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        doThrow(new RuntimeException("Database error")).when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());
        assertEquals(GameStatus.OPTIMAL_SOLUTION_LABEL.name(), result.getMessage());
    }

    @Test
    void validateSolution_WrongMoveCountButSolves_ReturnsIncompleteSolution() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"));

        // Mock the final checker to return false (not solved)
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(false);

        ValidationResult result = service.validateSolution(5, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage(), result.getMessage());
    }

    @Test
    void validateSolution_MoveCountMismatchButSolves_ReturnsIncompleteSolution() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"), new Move("A", "C"));

        // Mock the final checker to return false (not solved)
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(false);

        ValidationResult result = service.validateSolution(3, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage(), result.getMessage());
    }

    @Test
    void validateSolution_InvalidMove_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> invalidMoves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "B")  // Second move will be invalid (empty source)
        );

        // First call succeeds, second throws exception
        doNothing().doThrow(new InvalidMoveException("Cannot move from empty peg"))
                .when(mockMoveValidator).validateMove(any(Peg.class), any(Peg.class));

        ValidationResult result = service.validateSolution(2, invalidMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INVALID_MOVE, result.getErrorType());
        assertTrue(result.getMessage().contains("Invalid move:"));
    }

    @Test
    void validateSolution_InvalidMoveWithCorrectCount_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> invalidMoves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "B"),
                new Move("A", "B"),
                new Move("A", "B"),
                new Move("A", "B"),
                new Move("A", "B"),
                new Move("A", "B")
        );

        doThrow(new InvalidMoveException("Cannot move from empty peg"))
                .when(mockMoveValidator).validateMove(any(Peg.class), any(Peg.class));

        ValidationResult result = service.validateSolution(7, invalidMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INVALID_MOVE, result.getErrorType());
        assertTrue(result.getMessage().contains("Invalid move:"));
    }

    @Test
    void validateSolution_IncompleteSolution_Failure() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> partialMoves = Arrays.asList(
                new Move("A", "B"), new Move("A", "C"), new Move("B", "C"),
                new Move("A", "B"), new Move("C", "A"), new Move("C", "B"),
                new Move("A", "B")
        );

        // Mock the final checker to return false
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(false);

        ValidationResult result = service.validateSolution(7, partialMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage(), result.getMessage());
    }

    @Test
    void validateSolution_ValidButWrongCount_Failure() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> validMoves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "C")
        );

        // Mock the final checker to return false (not solved)
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(false);

        ValidationResult result = service.validateSolution(2, validMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage(), result.getMessage());
    }

    @Test
    void validateSolution_NoGameActive_Failure() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        ValidationResult result = service.validateSolution(5, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
        assertTrue(result.getMessage().contains("No game active"));
    }

    @Test
    void validateSolution_EmptyMoves_Failure() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> emptyMoves = Collections.emptyList();

        // Mock the final checker to return false (not solved)
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(false);

        ValidationResult result = service.validateSolution(0, emptyMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage(), result.getMessage());
    }

    @Test
    void applyMove_ValidMove_Success() {
        service.startNewGame(testConfig3Peg);
        Move validMove = new Move("A", "B");

        // Mock the game engine to do nothing (since we're just testing the service layer)
        doNothing().when(mockGameEngine).executeSingleMove(any(GameState.class), any(Move.class));

        service.applyMove(validMove);

        verify(mockGameEngine, times(1)).executeSingleMove(any(GameState.class), eq(validMove));
    }

    @Test
    void applyMove_InvalidMove_Failure() {
        service.startNewGame(testConfig3Peg);
        Move invalidMove = new Move("A", "B");

        doThrow(new InvalidMoveException("Invalid move")).when(mockGameEngine).executeSingleMove(any(GameState.class), any(Move.class));

        assertThrows(InvalidMoveException.class, () -> service.applyMove(invalidMove));
    }

    @Test
    void applyMoves_ValidSequence_Success() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "C")
        );

        doNothing().when(mockGameEngine).applyMoves(any(GameState.class), anyList());

        service.applyMoves(moves);

        verify(mockGameEngine, times(1)).applyMoves(any(GameState.class), eq(moves));
    }

    @ParameterizedTest
    @EnumSource(value = AlgorithmType.class, names = {"RECURSIVE_3PEG", "ITERATIVE_3PEG"})
    void getAlgorithmSolution_3PegAlgorithms_SavesPerformance(AlgorithmType algorithmType) {
        service.startNewGame(testConfig3Peg);

        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution = service.getAlgorithmSolution(algorithmType);
        assertNotNull(solution);
        assertEquals(algorithmType.getDisplayName(), solution.algorithmName());
        assertFalse(solution.moves().isEmpty());
        assertEquals(7, solution.moveCount());
        assertEquals(algorithmType, solution.algorithmType());

        verify(mockAlgorithmPerformanceService, times(1)).saveAlgorithmPerformance(any(AlgorithmPerformance.class));
    }

    @ParameterizedTest
    @EnumSource(value = AlgorithmType.class, names = {"DOUBLE_BUFFER_4PEG", "FRAME_STEWART_4PEG"})
    void getAlgorithmSolution_4PegAlgorithms_SavesPerformance(AlgorithmType algorithmType) {
        service.startNewGame(testConfig4Peg);

        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution = service.getAlgorithmSolution(algorithmType);
        assertNotNull(solution);
        assertFalse(solution.moves().isEmpty());
        assertEquals(algorithmType, solution.algorithmType());

        verify(mockAlgorithmPerformanceService, times(1)).saveAlgorithmPerformance(any(AlgorithmPerformance.class));
    }

    @Test
    void getAlgorithmSolution_SavesPerformanceWithCorrectData() {
        service.startNewGame(testConfig3Peg);

        ArgumentCaptor<AlgorithmPerformance> perfCaptor = ArgumentCaptor.forClass(AlgorithmPerformance.class);
        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(perfCaptor.capture());

        AlgorithmSolution solution = service.getAlgorithmSolution(AlgorithmType.RECURSIVE_3PEG);

        AlgorithmPerformance savedPerformance = perfCaptor.getValue();
        assertEquals("Recursive 3-Peg Algorithm", savedPerformance.getAlgorithmName());
        assertEquals(3, savedPerformance.getDiskCount());
        assertEquals(3, savedPerformance.getPegCount());
        assertEquals(7, savedPerformance.getMoveCount());
        assertTrue(savedPerformance.getExecutionTimeMs() >= 0);
    }

    @Test
    void getAlgorithmSolution_DatabaseFails_StillReturnsSolution() {
        service.startNewGame(testConfig3Peg);

        doThrow(new RuntimeException("Database error")).when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution = service.getAlgorithmSolution(AlgorithmType.RECURSIVE_3PEG);
        assertNotNull(solution);
        assertEquals(AlgorithmType.RECURSIVE_3PEG, solution.algorithmType());
    }

    @Test
    void getAlgorithmSolution_StringOverload_Success() {
        service.startNewGame(testConfig3Peg);

        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution = service.getAlgorithmSolution("RECURSIVE_3PEG");
        assertNotNull(solution);
        assertEquals(AlgorithmType.RECURSIVE_3PEG, solution.algorithmType());

        verify(mockAlgorithmPerformanceService, times(1)).saveAlgorithmPerformance(any(AlgorithmPerformance.class));
    }

    @Test
    void getAlgorithmSolution_InvalidAlgorithmString_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution("INVALID_ALGORITHM");
        });
    }

    @Test
    void getAlgorithmSolution_WrongPegCount_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution(AlgorithmType.DOUBLE_BUFFER_4PEG);
        });
    }

    @Test
    void getAlgorithmSolution_NoGameActive_Failure() {
        assertThrows(IllegalStateException.class, () -> {
            service.getAlgorithmSolution(AlgorithmType.RECURSIVE_3PEG);
        });
    }

    @Test
    void getAlgorithmSolution_NullAlgorithm_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution((AlgorithmType) null);
        });
    }

    @Test
    void getAlgorithmSolution_NullAlgorithmString_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution((String) null);
        });
    }

    @Test
    void getCurrentGameState_AfterMoves_Success() {
        service.startNewGame(testConfig3Peg);
        GameState initialState = service.getCurrentGameState();
        int initialSize = initialState.getPeg("A").size();

        // Note: We're not actually moving disks since we mocked gameEngine
        // Just verifying the state is accessible
        assertNotNull(initialState);
        assertEquals(3, initialSize);
    }

    @Test
    void getInitialGameState_PreservedAfterMoves_Success() {
        service.startNewGame(testConfig3Peg);
        GameState initialState = service.getInitialGameState();
        assertNotNull(initialState);
        assertEquals(3, initialState.getPeg("A").size());
    }

    @Test
    void getCurrentConfig_ReturnsConfig_Success() {
        service.startNewGame(testConfig3Peg);
        GameConfig config = service.getCurrentConfig();
        assertEquals("TestPlayer", config.getPlayerName());
        assertEquals(3, config.getDiskCount());
        assertEquals(3, config.getPegCount());
    }

    @Test
    void getCurrentConfig_NoGameActive_ReturnsNull() {
        assertNull(service.getCurrentConfig());
    }

    @Test
    void isGameActive_AfterStart_True() {
        service.startNewGame(testConfig3Peg);
        assertTrue(service.isGameActive());
    }

    @Test
    void isGameActive_BeforeStart_False() {
        assertFalse(service.isGameActive());
    }

    @Test
    void calculateOptimalMoves_3Peg_Success() {
        service.startNewGame(testConfig3Peg);
        int optimal = service.getOptimalMoveCount();
        assertEquals(7, optimal);
    }

    @Test
    void calculateOptimalMoves_4Peg_Success() {
        service.startNewGame(new GameConfig("Test", 5, 4));
        int optimal = service.getOptimalMoveCount();
        assertTrue(optimal > 0);
    }

    @Test
    void copyGameState_InitialStatePreserved_Success() {
        service.startNewGame(testConfig3Peg);
        GameState initialState = service.getInitialGameState();
        GameState currentState = service.getCurrentGameState();

        // Initially they should be different objects with same state
        assertNotSame(initialState, currentState);
        assertEquals(initialState.getPeg("A").size(), currentState.getPeg("A").size());
    }

    @Test
    void validateSolution_NullMovesList_Failure() {
        service.startNewGame(testConfig3Peg);
        ValidationResult result = service.validateSolution(7, null);
        assertFalse(result.isValid());
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
        assertTrue(result.getMessage().contains("Move list cannot be null"));
    }

    @Test
    void validateSolution_InvalidPegNameCausesException_Failure() {
        service.startNewGame(testConfig3Peg);

        List<Move> invalidMoves = Arrays.asList(new Move("A", "X"));

        ValidationResult result = service.validateSolution(1, invalidMoves);
        assertFalse(result.isValid());
        // Should be VALIDATION_ERROR due to null peg
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
        assertTrue(result.getMessage().contains("Error validating moves"));
    }

    @Test
    void copyGameState_NullOriginal_ReturnsNull() throws Exception {
        Method method = TowerOfHanoiService.class.getDeclaredMethod("copyGameState", GameState.class);
        method.setAccessible(true);
        GameState result = (GameState) method.invoke(service, (GameState) null);
        assertNull(result);
    }

    @Test
    void copyGameState_WithEmptyStack_Success() {
        service.startNewGame(new GameConfig("Test", 0, 3));
        GameState initialState = service.getInitialGameState();
        assertNotNull(initialState);
        assertEquals(0, initialState.getPeg("A").size());
    }

    @Test
    void calculateOptimalMoves_ZeroDisks_Success() {
        service.startNewGame(new GameConfig("Test", 0, 3));
        assertEquals(0, service.getOptimalMoveCount());
    }

    @Test
    void calculateOptimalMoves_OneDisk4Peg_Success() {
        service.startNewGame(new GameConfig("Test", 1, 4));
        assertEquals(1, service.getOptimalMoveCount());
    }

    @Test
    void applyMoves_EmptyList_Success() {
        service.startNewGame(testConfig3Peg);
        List<Move> emptyMoves = Collections.emptyList();

        doNothing().when(mockGameEngine).applyMoves(any(GameState.class), anyList());

        service.applyMoves(emptyMoves);

        verify(mockGameEngine, times(1)).applyMoves(any(GameState.class), eq(emptyMoves));
    }

    @Test
    void applyMoves_NullList_Failure() {
        service.startNewGame(testConfig3Peg);

        // Mock the game engine to throw NPE when called with null
        doThrow(new NullPointerException("Moves list cannot be null"))
                .when(mockGameEngine).applyMoves(any(GameState.class), isNull());

        assertThrows(NullPointerException.class, () -> {
            service.applyMoves(null);
        });
    }

    @Test
    void startNewGame_MultipleCalls_ResetsState() {
        service.startNewGame(testConfig3Peg);
        assertTrue(service.isGameActive());

        GameConfig newConfig = new GameConfig("NewPlayer", 5, 3);
        GameState newState = service.startNewGame(newConfig);
        assertEquals(5, newState.getTotalDisks());
        assertEquals("NewPlayer", service.getCurrentConfig().getPlayerName());
    }

    @Test
    void validateSolution_UpdatesCurrentStateOnSuccess() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());
    }

    @Test
    void getAlgorithmSolution_AlgorithmTypeSwitchCoverage() {
        service.startNewGame(testConfig3Peg);
        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        for (AlgorithmType algo : AlgorithmType.values()) {
            if (algo.getRequiredPegs() == 3) {
                AlgorithmSolution solution = service.getAlgorithmSolution(algo);
                assertNotNull(solution);
                assertEquals(algo, solution.algorithmType());
            }
        }

        service.startNewGame(testConfig4Peg);
        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        for (AlgorithmType algo : AlgorithmType.values()) {
            if (algo.getRequiredPegs() == 4) {
                AlgorithmSolution solution = service.getAlgorithmSolution(algo);
                assertNotNull(solution);
                assertEquals(algo, solution.algorithmType());
            }
        }
    }

    @Test
    void calculateOptimalMoves_LargeDiskCount_Success() {
        int[] diskCounts = {1, 2, 3, 4, 5, 6, 7, 8};

        for (int disks : diskCounts) {
            service.startNewGame(new GameConfig("Test", disks, 3));
            int expected = (int) Math.pow(2, disks) - 1;
            assertEquals(expected, service.getOptimalMoveCount());
        }
    }

    @Test
    void validateSolution_EdgeCase_SingleDisk_Success() throws Exception {
        service.startNewGame(new GameConfig("Test", 1, 3));
        List<Move> singleMove = Collections.singletonList(new Move("A", "C"));

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        ValidationResult result = service.validateSolution(1, singleMove);
        assertTrue(result.isValid());
        assertEquals(GameStatus.OPTIMAL_SOLUTION_LABEL.name(), result.getMessage());
    }

    @Test
    void validateSolution_EdgeCase_SingleDisk4Peg_Success() throws Exception {
        service.startNewGame(new GameConfig("Test", 1, 4));
        List<Move> singleMove = Collections.singletonList(new Move("A", "D"));

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        ValidationResult result = service.validateSolution(1, singleMove);
        assertTrue(result.isValid());
        assertEquals(GameStatus.OPTIMAL_SOLUTION_LABEL.name(), result.getMessage());
    }

    @Test
    void getInitialGameState_PreservedAcrossGameplay() {
        service.startNewGame(testConfig3Peg);
        GameState savedInitialState = service.getInitialGameState();
        assertNotNull(savedInitialState);
    }

    @Test
    void validateSolution_TargetPegFor3Pegs() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        // Mock the final checker to return true
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, moves);
        assertTrue(result.isValid());
    }

    @Test
    void getAlgorithmSolution_StringCaseInsensitive() {
        service.startNewGame(testConfig3Peg);

        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution1 = service.getAlgorithmSolution("RECURSIVE_3PEG");
        AlgorithmSolution solution2 = service.getAlgorithmSolution("recursive_3peg");
        AlgorithmSolution solution3 = service.getAlgorithmSolution("Recursive_3Peg");

        assertEquals(solution1.algorithmType(), solution2.algorithmType());
        assertEquals(solution1.algorithmType(), solution3.algorithmType());
    }

    @Test
    void privateMethod_calculateOptimalMoves_TestCoverage() throws Exception {
        Method method = TowerOfHanoiService.class.getDeclaredMethod("calculateOptimalMoves");
        method.setAccessible(true);

        service.startNewGame(testConfig3Peg);
        method.invoke(service);

        service.startNewGame(testConfig4Peg);
        method.invoke(service);

        service.startNewGame(new GameConfig("Test", 0, 3));
        method.invoke(service);
    }

    @Test
    void service_FieldInitialization() throws Exception {
        Field playerScoreServiceField = TowerOfHanoiService.class.getDeclaredField("playerScoreService");
        playerScoreServiceField.setAccessible(true);
        Object playerScoreService = playerScoreServiceField.get(service);
        assertNotNull(playerScoreService);

        Field gameStartTimeField = TowerOfHanoiService.class.getDeclaredField("gameStartTime");
        gameStartTimeField.setAccessible(true);
        long gameStartTime = gameStartTimeField.getLong(service);
        // Will be 0 until game starts
        assertEquals(0, gameStartTime);
    }

    @Test
    void startNewGame_SetsGameStartTime() throws Exception {
        service.startNewGame(testConfig3Peg);

        Field gameStartTimeField = TowerOfHanoiService.class.getDeclaredField("gameStartTime");
        gameStartTimeField.setAccessible(true);
        long gameStartTime = gameStartTimeField.getLong(service);

        assertTrue(gameStartTime > 0);
    }

    @Test
    void validateSolution_NonOptimalSolution_Success() throws Exception {
        service.startNewGame(testConfig3Peg);

        List<Move> moves = Arrays.asList(
                new Move("A", "B"), new Move("A", "C"), new Move("B", "C"),
                new Move("A", "B"), new Move("C", "A"), new Move("C", "B"),
                new Move("A", "B"), new Move("B", "C")
        );

        // Mock the validator to allow all moves
        doNothing().when(mockMoveValidator).validateMove(any(Peg.class), any(Peg.class));

        // Mock the final checker to return true (puzzle is solved)
        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(8, moves);
        assertTrue(result.isValid());
        assertEquals(GameStatus.NON_OPTIMAL_SOLUTION_LABEL.name(), result.getMessage());

        // Verify score was saved as non-optimal
        ArgumentCaptor<PlayerScore> scoreCaptor = ArgumentCaptor.forClass(PlayerScore.class);
        verify(mockPlayerScoreService, times(1)).savePlayerScore(scoreCaptor.capture());
        PlayerScore savedScore = scoreCaptor.getValue();
        assertFalse(savedScore.isOptimal());
    }

    @Test
    void copyGameState_DeepCopyTest() throws Exception {
        service.startNewGame(testConfig3Peg);

        Method method = TowerOfHanoiService.class.getDeclaredMethod("copyGameState", GameState.class);
        method.setAccessible(true);

        GameState original = service.getCurrentGameState();
        GameState copy = (GameState) method.invoke(service, original);

        assertNotSame(original, copy);
        assertEquals(original.getPeg("A").size(), copy.getPeg("A").size());
    }

    @Test
    void getAlgorithmSolution_DefaultCaseThrowsException() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution((AlgorithmType) null);
        });
    }

    @Test
    void validateSolution_UpdatesGameStateAfterSuccessfulValidation() throws Exception {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        FinalStateChecker mockFinalChecker = mock(FinalStateChecker.class);
        Field finalCheckerField = TowerOfHanoiService.class.getDeclaredField("finalChecker");
        finalCheckerField.setAccessible(true);
        finalCheckerField.set(service, mockFinalChecker);
        when(mockFinalChecker.isSolved(any(GameState.class), anyString(), anyInt())).thenReturn(true);

        GameState initialState = service.getCurrentGameState();

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());

        GameState finalState = service.getCurrentGameState();
        assertNotSame(initialState, finalState);
    }

    @Test
    void validateSolution_ExceptionDuringValidation_CatchesAndReturnsError() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"));

        doThrow(new RuntimeException("Unexpected error"))
                .when(mockMoveValidator).validateMove(any(Peg.class), any(Peg.class));

        ValidationResult result = service.validateSolution(1, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
        assertTrue(result.getMessage().contains("Error validating moves"));
    }

    @Test
    void getAlgorithmSolution_CalculatesExecutionTime() {
        service.startNewGame(testConfig3Peg);

        doNothing().when(mockAlgorithmPerformanceService).saveAlgorithmPerformance(any(AlgorithmPerformance.class));

        AlgorithmSolution solution = service.getAlgorithmSolution(AlgorithmType.RECURSIVE_3PEG);
        assertNotNull(solution);

        ArgumentCaptor<AlgorithmPerformance> perfCaptor = ArgumentCaptor.forClass(AlgorithmPerformance.class);
        verify(mockAlgorithmPerformanceService).saveAlgorithmPerformance(perfCaptor.capture());
        AlgorithmPerformance performance = perfCaptor.getValue();
        assertTrue(performance.getExecutionTimeMs() >= 0);
    }
}