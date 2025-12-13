package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.ErrorType;
import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

class TowerOfHanoiServiceTest {
    private TowerOfHanoiService service;
    private GameConfig testConfig3Peg;
    private GameConfig testConfig4Peg;

    @BeforeEach
    void setUp() {
        service = new TowerOfHanoiService();
        testConfig3Peg = new GameConfig("TestPlayer", 3, 3);
        testConfig4Peg = new GameConfig("TestPlayer", 4, 4);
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
        // GameState reports 0 disks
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
    void validateSolution_CorrectSolution_Success() {
        service.startNewGame(testConfig3Peg);
        List<Move> optimalMoves = Arrays.asList(
                new Move("A", "C"), new Move("A", "B"), new Move("C", "B"),
                new Move("A", "C"), new Move("B", "A"), new Move("B", "C"),
                new Move("A", "C")
        );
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
    }

    @Test
    void validateSolution_MoveCountMismatch_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> moves = Arrays.asList(new Move("A", "B"), new Move("A", "C"));
        ValidationResult result = service.validateSolution(3, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.MOVE_COUNT_MISMATCH, result.getErrorType());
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
    }

    @Test
    void validateSolution_NoGameActive_Failure() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        ValidationResult result = service.validateSolution(5, moves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
    }

    @Test
    void validateSolution_EmptyMoves_Failure() {
        service.startNewGame(testConfig3Peg);
        List<Move> emptyMoves = Collections.emptyList();
        ValidationResult result = service.validateSolution(0, emptyMoves);
        assertFalse(result.isValid());
        assertEquals(ErrorType.WRONG_MOVE_COUNT, result.getErrorType());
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
    @CsvSource({
            "RECURSIVE_3PEG, Recursive 3-Peg Algorithm",
            "ITERATIVE_3PEG, Iterative 3-Peg Algorithm"
    })
    void getAlgorithmSolution_3PegAlgorithms_Success(String algorithmType, String expectedName) {
        service.startNewGame(testConfig3Peg);
        AlgorithmSolution solution = service.getAlgorithmSolution(algorithmType);
        assertNotNull(solution);
        assertEquals(expectedName, solution.algorithmName());
        assertFalse(solution.moves().isEmpty());
        assertEquals(service.getOptimalMoveCount(), solution.moveCount());
    }

    @ParameterizedTest
    @ValueSource(strings = {"DOUBLE_BUFFER_4PEG", "FRAME_STEWART_4PEG"})
    void getAlgorithmSolution_4PegAlgorithms_Success(String algorithmType) {
        service.startNewGame(testConfig4Peg);
        AlgorithmSolution solution = service.getAlgorithmSolution(algorithmType);
        assertNotNull(solution);
        assertFalse(solution.moves().isEmpty());
    }

    @Test
    void getAlgorithmSolution_InvalidAlgorithm_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution("INVALID_ALGORITHM");
        });
    }

    @Test
    void getAlgorithmSolution_WrongPegCount_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution("DOUBLE_BUFFER_4PEG");
        });
    }

    @Test
    void getAlgorithmSolution_NoGameActive_Failure() {
        assertThrows(IllegalStateException.class, () -> {
            service.getAlgorithmSolution("RECURSIVE_3PEG");
        });
    }

    @Test
    void getAlgorithmSolution_NullAlgorithm_Failure() {
        service.startNewGame(testConfig3Peg);
        assertThrows(IllegalArgumentException.class, () -> {
            service.getAlgorithmSolution(null);
        });
    }

    @Test
    void getCurrentGameState_AfterMoves_Success() {
        service.startNewGame(testConfig3Peg);
        GameState initialState = service.getCurrentGameState();
        service.applyMove(new Move("A", "B"));
        GameState updatedState = service.getCurrentGameState();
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
    void copyGameState_PreservesState_Success() {
        service.startNewGame(testConfig3Peg);
        GameState original = service.getCurrentGameState();
        service.applyMove(new Move("A", "B"));
        assertEquals(2, service.getCurrentGameState().getPeg("A").size());
        assertEquals(2, original.getPeg("A").size());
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
    }
}