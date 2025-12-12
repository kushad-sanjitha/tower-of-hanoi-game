package com.example.hanoi.towerofhanoi.integration;

import com.example.hanoi.towerofhanoi.algorithm.Hanoi3PegSolver;
import com.example.hanoi.towerofhanoi.algorithm.Hanoi4PegSolver;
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
        List<Move> moves = Hanoi4PegSolver.solve(numDisks, "A", "B", "C", "D");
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

        List<Move> moves = Hanoi4PegSolver.solve(numDisks, "A", targetPeg, aux1, aux2);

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

        List<Move> moves = Hanoi3PegSolver.solve(numDisks, "A", "C", "B");

        assertDoesNotThrow(() -> engine.applyMoves(state, moves));
        assertTrue(checker.isSolved(state, "C", numDisks));

        // Ensure all other pegs are empty
        for (Peg peg : state.getPegs().values()) {
            if (!peg.getName().equals("C")) {
                assertTrue(peg.getStack().isEmpty());
            }
        }
    }

}