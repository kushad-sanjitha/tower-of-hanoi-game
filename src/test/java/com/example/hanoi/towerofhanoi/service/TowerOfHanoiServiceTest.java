package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.AlgorithmType;
import com.example.hanoi.towerofhanoi.enums.ErrorType;
import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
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

    @InjectMocks
    private TowerOfHanoiService service;

    private GameConfig testConfig3Peg;
    private GameConfig testConfig4Peg;

    @BeforeEach
    void setUp() throws Exception {
        testConfig3Peg = new GameConfig("TestPlayer", 3, 3);
        testConfig4Peg = new GameConfig("TestPlayer", 4, 4);

        Field playerScoreServiceField = TowerOfHanoiService.class.getDeclaredField("playerScoreService");
        playerScoreServiceField.setAccessible(true);
        playerScoreServiceField.set(service, mockPlayerScoreService);

        Field algorithmPerformanceServiceField = TowerOfHanoiService.class.getDeclaredField("algorithmPerformanceService");
        algorithmPerformanceServiceField.setAccessible(true);
        algorithmPerformanceServiceField.set(service, mockAlgorithmPerformanceService);

        Field gameStartTimeField = TowerOfHanoiService.class.getDeclaredField("gameStartTime");
        gameStartTimeField.setAccessible(true);
        gameStartTimeField.set(service, 0L);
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
    void validateSolution_CorrectSolution_SavesToDatabase() {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());
        assertEquals("CONGRATULATIONS! You solved it optimally!", result.getMessage());
        assertNull(result.getErrorType());

        verify(mockPlayerScoreService, times(1)).savePlayerScore(any(PlayerScore.class));
    }

    @Test
    void validateSolution_CorrectSolution_SavesScoreWithCorrectData() {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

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
    void validateSolution_SuccessButDatabaseFails_StillReturnsSuccess() {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        doThrow(new RuntimeException("Database error")).when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());
        assertEquals("CONGRATULATIONS! You solved it optimally!", result.getMessage());
    }

    @Test
    void validateSolution_WrongMoveCount_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        ValidationResult result = service.validateSolution(5, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.MOVE_COUNT_MISMATCH, result.getErrorType());
        assertTrue(result.getMessage().contains("Sequence has 1 moves, but you guessed 5"));
    }

    @Test
    void validateSolution_MoveCountMismatch_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"), new Move("A", "C"));
        ValidationResult result = service.validateSolution(3, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.MOVE_COUNT_MISMATCH, result.getErrorType());
        assertTrue(result.getMessage().contains("Sequence has 2 moves, but you guessed 3"));
    }

    @Test
    void validateSolution_InvalidMove_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> invalidMoves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "B")
        );
        ValidationResult result = service.validateSolution(2, invalidMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.WRONG_MOVE_COUNT, result.getErrorType());
        assertTrue(result.getMessage().contains("The optimal number of moves is 7"));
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
        ValidationResult result = service.validateSolution(7, invalidMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INVALID_MOVE, result.getErrorType());
        assertTrue(result.getMessage().startsWith("Invalid move:"));
    }

    @Test
    void validateSolution_IncompleteSolution_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> partialMoves = Arrays.asList(
                new Move("A", "B"), new Move("A", "C"), new Move("B", "C"),
                new Move("A", "B"), new Move("C", "A"), new Move("C", "B"),
                new Move("A", "B")
        );
        ValidationResult result = service.validateSolution(7, partialMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());
        assertEquals("Moves are valid but don't solve the puzzle.", result.getMessage());
    }

    @Test
    void validateSolution_ValidButWrongCount_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> validMoves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "C")
        );
        ValidationResult result = service.validateSolution(2, validMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.WRONG_MOVE_COUNT, result.getErrorType());
        assertTrue(result.getMessage().contains("The optimal number of moves is 7"));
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
    void validateSolution_EmptyMoves_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> emptyMoves = Collections.emptyList();
        ValidationResult result = service.validateSolution(0, emptyMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.WRONG_MOVE_COUNT, result.getErrorType());
        assertTrue(result.getMessage().contains("The optimal number of moves is 7"));
    }

    @Test
    void applyMove_ValidMove_Success() {
        service.startNewGame(testConfig3Peg);
        Move validMove = new Move("A", "B");
        service.applyMove(validMove);
        GameState state = service.getCurrentGameState();
        assertEquals(2, state.getPeg("A").size());
        assertEquals(1, state.getPeg("B").size());
    }

    @Test
    void applyMove_InvalidMove_Failure() {
        service.startNewGame(testConfig3Peg);
        service.applyMove(new Move("A", "B"));
        service.applyMove(new Move("A", "C"));
        Move invalidMove = new Move("C", "B");
        assertThrows(InvalidMoveException.class, () -> service.applyMove(invalidMove));
    }

    @Test
    void applyMoves_ValidSequence_Success() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "C")
        );
        service.applyMoves(moves);
        GameState state = service.getCurrentGameState();
        assertEquals(1, state.getPeg("A").size());
        assertEquals(1, state.getPeg("B").size());
        assertEquals(1, state.getPeg("C").size());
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
        assertEquals(service.getOptimalMoveCount(), solution.moveCount());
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
        service.applyMove(new Move("A", "B"));
        GameState updatedState = service.getCurrentGameState();
        assertSame(initialState, updatedState);
        assertEquals(2, updatedState.getPeg("A").size());
        assertEquals(2, initialState.getPeg("A").size());
    }

    @Test
    void getInitialGameState_PreservedAfterMoves_Success() {
        service.startNewGame(testConfig3Peg);
        GameState initialState = service.getInitialGameState();
        service.applyMove(new Move("A", "B"));
        service.applyMove(new Move("A", "C"));
        assertEquals(3, initialState.getPeg("A").size());
        assertEquals(0, initialState.getPeg("B").size());
        assertEquals(0, initialState.getPeg("C").size());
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

        service.applyMove(new Move("A", "B"));
        service.applyMove(new Move("A", "C"));

        assertEquals(3, initialState.getPeg("A").size());
        assertEquals(0, initialState.getPeg("B").size());
        assertEquals(0, initialState.getPeg("C").size());

        GameState currentState = service.getCurrentGameState();
        assertEquals(1, currentState.getPeg("A").size());
        assertEquals(1, currentState.getPeg("B").size());
        assertEquals(1, currentState.getPeg("C").size());

        assertNotSame(initialState, currentState);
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

        int optimalMoves = service.getOptimalMoveCount();

        List<Move> invalidMoves = new ArrayList<>();
        for (int i = 0; i < optimalMoves; i++) {
            invalidMoves.add(new Move("A", "X"));
        }

        ValidationResult result = service.validateSolution(optimalMoves, invalidMoves);
        assertFalse(result.isValid());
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
        service.applyMoves(emptyMoves);
        GameState state = service.getCurrentGameState();
        assertEquals(3, state.getPeg("A").size());
    }

    @Test
    void applyMoves_NullList_Failure() {
        service.startNewGame(testConfig3Peg);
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
    void validateSolution_UpdatesCurrentStateOnSuccess() {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

        doNothing().when(mockPlayerScoreService).savePlayerScore(any(PlayerScore.class));

        assertEquals(3, service.getCurrentGameState().getPeg("A").size());
        assertEquals(0, service.getCurrentGameState().getPeg("C").size());

        ValidationResult result = service.validateSolution(7, optimalMoves);
        assertTrue(result.isValid());

        assertEquals(0, service.getCurrentGameState().getPeg("A").size());
        assertEquals(3, service.getCurrentGameState().getPeg("C").size());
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
    void validateSolution_EdgeCase_SingleDisk_Success() {
        service.startNewGame(new GameConfig("Test", 1, 3));
        List<Move> singleMove = Collections.singletonList(new Move("A", "C"));
        ValidationResult result = service.validateSolution(1, singleMove);
        assertTrue(result.isValid());
    }

    @Test
    void validateSolution_EdgeCase_SingleDisk4Peg_Success() {
        service.startNewGame(new GameConfig("Test", 1, 4));
        List<Move> singleMove = Collections.singletonList(new Move("A", "D"));
        ValidationResult result = service.validateSolution(1, singleMove);
        assertTrue(result.isValid());
    }

    @Test
    void getInitialGameState_PreservedAcrossGameplay() {
        service.startNewGame(testConfig3Peg);
        GameState savedInitialState = service.getInitialGameState();

        for (int i = 0; i < 5; i++) {
            try {
                service.applyMove(new Move("A", "B"));
                service.applyMove(new Move("B", "A"));
            } catch (Exception e) {
            }
        }

        GameState currentInitialState = service.getInitialGameState();

        assertSame(savedInitialState, currentInitialState);

        assertEquals(3, savedInitialState.getPeg("A").size());
        assertEquals(3, currentInitialState.getPeg("A").size());
        assertEquals(0, savedInitialState.getPeg("B").size());
        assertEquals(0, currentInitialState.getPeg("B").size());
    }

    @Test
    void copyGameState_DeepCopyTest() {
        service.startNewGame(testConfig3Peg);
        GameState original = service.getCurrentGameState();
        GameState copy = service.getInitialGameState();
        service.applyMove(new Move("A", "B"));
        assertEquals(3, copy.getPeg("A").size());
        assertEquals(0, copy.getPeg("B").size());
        assertEquals(2, original.getPeg("A").size());
        assertEquals(1, original.getPeg("B").size());
    }

    @Test
    void validateSolution_TargetPegFor3Pegs() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );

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
}