package com.example.hanoi.towerofhanoi.integration;

import com.example.hanoi.towerofhanoi.algorithm.*;
import com.example.hanoi.towerofhanoi.engine.FinalStateChecker;
import com.example.hanoi.towerofhanoi.engine.GameEngine;
import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.GameState;
import com.example.hanoi.towerofhanoi.model.Move;
import com.example.hanoi.towerofhanoi.model.Peg;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HanoiPegSimulationTest {

    private GameState state;
    private GameEngine engine;
    private FinalStateChecker checker;

    private void setupGame(int numDisks) {
        state = new GameState(4, numDisks);
        state.addPeg(new Peg("A"));
        state.addPeg(new Peg("B"));
        state.addPeg(new Peg("C"));
        state.addPeg(new Peg("D"));

        Peg pegA = state.getPegs().get("A");
        for (int size = numDisks; size >= 1; size--) {
            pegA.push(new Disk(size));
        }

        engine = new GameEngine();
        checker = new FinalStateChecker();
    }

    @ParameterizedTest(name = "Full game simulation with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void testFullGameHappyPath(int numDisks) {
        setupGame(numDisks);

        // Use correct peg ordering: source=A, target=B, aux1=C, aux2=D
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(numDisks, "A", "B", "C", "D");
        System.out.println("Solving " + numDisks + " disks with moves: " + moves.size());

        assertDoesNotThrow(() -> engine.applyMoves(state, moves));

        // Target peg is B
        assertTrue(checker.isSolved(state, "B", numDisks),
                "Peg B should contain all disks in correct order");

        // All other pegs should be empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals("B")) {
                assertTrue(peg.getStack().isEmpty(),
                        "Peg " + peg.getName() + " should be empty but contains " +
                                peg.getStack().size() + " disks");
            }
        }
    }

    @ParameterizedTest(name = "Full game simulation with {0} disks to target peg {1}")
    @CsvSource({
            "2, B",
            "3, C",
            "4, D"
    })
    void testFullGameDifferentTarget(int numDisks, String targetPeg) {
        setupGame(numDisks);

        // Determine which pegs are available as auxiliaries
        // We need to pass 4 distinct peg names
        String[] allPegs = {"A", "B", "C", "D"};
        String aux1 = null, aux2 = null;

        for (String peg : allPegs) {
            if (!peg.equals("A") && !peg.equals(targetPeg)) {
                if (aux1 == null) {
                    aux1 = peg;
                } else if (aux2 == null) {
                    aux2 = peg;
                }
            }
        }

        List<Move> moves = FrameStewartHanoi4PegSolver.solve(numDisks, "A", targetPeg, aux1, aux2);

        assertDoesNotThrow(() -> engine.applyMoves(state, moves),
                "Moves should be valid. Moves: " + moves);

        // Target peg check
        assertTrue(checker.isSolved(state, targetPeg, numDisks),
                "Target peg " + targetPeg + " should contain all disks in correct order");

        // All other pegs empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals(targetPeg)) {
                assertTrue(peg.getStack().isEmpty(),
                        "Peg " + peg.getName() + " should be empty");
            }
        }
    }

    @ParameterizedTest(name = "Invalid move test with {0} disks")
    @ValueSource(ints = {2, 3, 4})
    void testInvalidMove(int numDisks) {
        setupGame(numDisks);

        // Move the smallest disk first (valid)
        engine.executeSingleMove(state, new Move("A", "B"));

        // Try moving larger disk onto smaller → should throw
        Move illegalMove = new Move("A", "B");
        assertThrows(RuntimeException.class, () -> engine.executeSingleMove(state, illegalMove));
    }

    @ParameterizedTest(name = "3-Peg Full game simulation with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void test3PegSolverFullSimulation(int numDisks) {
        state = new GameState(3, numDisks);
        state.addPeg(new Peg("A"));
        state.addPeg(new Peg("B"));
        state.addPeg(new Peg("C"));

        Peg pegA = state.getPeg("A");
        for (int i = numDisks; i >= 1; i--) pegA.push(new Disk(i));

        engine = new GameEngine();
        checker = new FinalStateChecker();

        List<Move> moves = RecursiveHanoi3PegSolver.solve(numDisks, "A", "C", "B");

        assertDoesNotThrow(() -> engine.applyMoves(state, moves));
        assertTrue(checker.isSolved(state, "C", numDisks));

        // Ensure all other pegs are empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals("C")) {
                assertTrue(peg.getStack().isEmpty());
            }
        }
    }

    // NEW INTEGRATION TESTS FOR ADDITIONAL ALGORITHMS

    @ParameterizedTest(name = "Iterative 3-Peg solver with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void testIterative3PegSolverFullSimulation(int numDisks) {
        // Setup 3-peg game
        state = new GameState(3, numDisks);
        state.addPeg(new Peg("A"));
        state.addPeg(new Peg("B"));
        state.addPeg(new Peg("C"));

        Peg pegA = state.getPeg("A");
        for (int i = numDisks; i >= 1; i--) pegA.push(new Disk(i));

        engine = new GameEngine();
        checker = new FinalStateChecker();

        // Use Iterative solver
        List<Move> moves = IterativeHanoi3PegSolver.solve(numDisks, "A", "C", "B");

        assertDoesNotThrow(() -> engine.applyMoves(state, moves),
                "Iterative solver should produce valid moves for " + numDisks + " disks");

        assertTrue(checker.isSolved(state, "C", numDisks),
                "All disks should be on target peg C after iterative solution");

        // Verify other pegs are empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals("C")) {
                assertTrue(peg.getStack().isEmpty(),
                        "Peg " + peg.getName() + " should be empty");
            }
        }
    }

    @ParameterizedTest(name = "Double Buffer 4-Peg solver with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void testDoubleBuffer4PegSolverFullSimulation(int numDisks) {
        setupGame(numDisks);

        // Use Double Buffer solver
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(numDisks, "A", "D", "B", "C");

        assertDoesNotThrow(() -> engine.applyMoves(state, moves),
                "DoubleBuffer solver should produce valid moves for " + numDisks + " disks");

        assertTrue(checker.isSolved(state, "D", numDisks),
                "All disks should be on target peg D after double-buffer solution");

        // Verify other pegs are empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals("D")) {
                assertTrue(peg.getStack().isEmpty(),
                        "Peg " + peg.getName() + " should be empty");
            }
        }
    }

    @ParameterizedTest(name = "Compare 4-Peg algorithms with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void testCompare4PegAlgorithms(int numDisks) {
        setupGame(numDisks);

        // Get solutions from both 4-peg algorithms
        List<Move> frameStewartMoves = FrameStewartHanoi4PegSolver.solve(numDisks, "A", "D", "B", "C");
        List<Move> doubleBufferMoves = DoubleBufferHanoi4PegSolver.solve(numDisks, "A", "D", "B", "C");

        // Both should produce valid solutions
        GameState state1 = createFreshState(numDisks);
        GameState state2 = createFreshState(numDisks);

        assertDoesNotThrow(() -> engine.applyMoves(state1, frameStewartMoves),
                "Frame-Stewart moves should be valid");
        assertDoesNotThrow(() -> engine.applyMoves(state2, doubleBufferMoves),
                "DoubleBuffer moves should be valid");

        assertTrue(checker.isSolved(state1, "D", numDisks),
                "Frame-Stewart should solve the puzzle");
        assertTrue(checker.isSolved(state2, "D", numDisks),
                "DoubleBuffer should solve the puzzle");

        // Frame-Stewart should be optimal (fewer or equal moves)
        assertTrue(frameStewartMoves.size() <= doubleBufferMoves.size(),
                "Frame-Stewart should use fewer or equal moves than DoubleBuffer for " + numDisks + " disks. " +
                        "Frame-Stewart: " + frameStewartMoves.size() + ", DoubleBuffer: " + doubleBufferMoves.size());
    }

    @ParameterizedTest(name = "Compare 3-Peg algorithms with {0} disks")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void testCompare3PegAlgorithms(int numDisks) {
        // Setup 3-peg game
        state = new GameState(3, numDisks);
        state.addPeg(new Peg("A"));
        state.addPeg(new Peg("B"));
        state.addPeg(new Peg("C"));

        Peg pegA = state.getPeg("A");
        for (int i = numDisks; i >= 1; i--) pegA.push(new Disk(i));

        engine = new GameEngine();
        checker = new FinalStateChecker();

        // Get solutions from both 3-peg algorithms
        List<Move> recursiveMoves = RecursiveHanoi3PegSolver.solve(numDisks, "A", "C", "B");
        List<Move> iterativeMoves = IterativeHanoi3PegSolver.solve(numDisks, "A", "C", "B");

        // Both should produce the same number of moves (optimal)
        assertEquals(recursiveMoves.size(), iterativeMoves.size(),
                "Both 3-peg algorithms should produce same number of moves for " + numDisks + " disks");

        // Both should be valid solutions
        GameState state1 = createFresh3PegState(numDisks);
        GameState state2 = createFresh3PegState(numDisks);

        assertDoesNotThrow(() -> engine.applyMoves(state1, recursiveMoves),
                "Recursive moves should be valid");
        assertDoesNotThrow(() -> engine.applyMoves(state2, iterativeMoves),
                "Iterative moves should be valid");

        assertTrue(checker.isSolved(state1, "C", numDisks),
                "Recursive should solve the puzzle");
        assertTrue(checker.isSolved(state2, "C", numDisks),
                "Iterative should solve the puzzle");
    }

    @ParameterizedTest(name = "Test DoubleBuffer algorithm different targets with {0} disks")
    @CsvSource({
            "2, B",
            "3, C",
            "4, D"
    })
    void testDoubleBufferDifferentTargets(int numDisks, String targetPeg) {
        setupGame(numDisks);

        // Determine auxiliary pegs for DoubleBuffer
        String[] allPegs = {"A", "B", "C", "D"};
        String aux1 = null, aux2 = null;

        for (String peg : allPegs) {
            if (!peg.equals("A") && !peg.equals(targetPeg)) {
                if (aux1 == null) {
                    aux1 = peg;
                } else if (aux2 == null) {
                    aux2 = peg;
                }
            }
        }

        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(numDisks, "A", targetPeg, aux1, aux2);

        assertDoesNotThrow(() -> engine.applyMoves(state, moves),
                "DoubleBuffer should produce valid moves for target " + targetPeg);

        assertTrue(checker.isSolved(state, targetPeg, numDisks),
                "All disks should be on target peg " + targetPeg);
    }

    @ParameterizedTest(name = "Test Iterative 3-Peg different peg configurations with {0} disks")
    @CsvSource({
            "2, A, B, C",
            "3, A, C, B",
            "4, B, A, C"
    })
    void testIterative3PegDifferentConfigs(int numDisks, String source, String target, String auxiliary) {
        // Setup 3-peg game
        state = new GameState(3, numDisks);
        state.addPeg(new Peg(source));
        state.addPeg(new Peg(auxiliary));
        state.addPeg(new Peg(target));

        Peg sourcePeg = state.getPeg(source);
        for (int i = numDisks; i >= 1; i--) sourcePeg.push(new Disk(i));

        engine = new GameEngine();
        checker = new FinalStateChecker();

        List<Move> moves = IterativeHanoi3PegSolver.solve(numDisks, source, target, auxiliary);

        assertDoesNotThrow(() -> engine.applyMoves(state, moves),
                "Iterative solver should work with different peg configurations");

        assertTrue(checker.isSolved(state, target, numDisks),
                "All disks should be on target peg " + target);
    }

    private GameState createFreshState(int numDisks) {
        GameState freshState = new GameState(4, numDisks);
        freshState.addPeg(new Peg("A"));
        freshState.addPeg(new Peg("B"));
        freshState.addPeg(new Peg("C"));
        freshState.addPeg(new Peg("D"));

        Peg pegA = freshState.getPeg("A");
        for (int size = numDisks; size >= 1; size--) {
            pegA.push(new Disk(size));
        }
        return freshState;
    }

    private GameState createFresh3PegState(int numDisks) {
        GameState freshState = new GameState(3, numDisks);
        freshState.addPeg(new Peg("A"));
        freshState.addPeg(new Peg("B"));
        freshState.addPeg(new Peg("C"));

        Peg pegA = freshState.getPeg("A");
        for (int i = numDisks; i >= 1; i--) pegA.push(new Disk(i));
        return freshState;
    }
}