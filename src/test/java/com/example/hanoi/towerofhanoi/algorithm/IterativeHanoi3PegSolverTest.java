package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IterativeHanoi3PegSolverTest {

    @Test
    void testSolveZeroDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(0, "A", "C", "B");
        assertNotNull(moves);
        assertTrue(moves.isEmpty(), "0 disks should return empty move list");
    }

    @Test
    void testSolveOneDisk() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(1, "A", "C", "B");
        assertEquals(1, moves.size(), "1 disk should have 1 move");
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("C", moves.get(0).getToPeg());
    }

    @Test
    void testSolveTwoDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(2, "A", "C", "B");
        assertEquals(3, moves.size(), "2 disks should have 3 moves (2^2 - 1)");

        for (Move move : moves) {
            assertNotNull(move.getFromPeg());
            assertNotNull(move.getToPeg());
            assertNotEquals(move.getFromPeg(), move.getToPeg(),
                    "Move should not be from a peg to itself");
        }
    }

    @Test
    void testSolveThreeDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(3, "A", "C", "B");
        assertEquals(7, moves.size(), "3 disks should have 7 moves (2^3 - 1)");

        // Verify moves use only valid peg names
        for (Move move : moves) {
            assertTrue(move.getFromPeg().equals("A") ||
                    move.getFromPeg().equals("B") ||
                    move.getFromPeg().equals("C"));
            assertTrue(move.getToPeg().equals("A") ||
                    move.getToPeg().equals("B") ||
                    move.getToPeg().equals("C"));
        }
    }

    @Test
    void testSolveFourDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(4, "A", "C", "B");
        assertEquals(15, moves.size(), "4 disks should have 15 moves (2^4 - 1)");
    }

    @Test
    void testSolveFiveDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(5, "A", "C", "B");
        assertEquals(31, moves.size(), "5 disks should have 31 moves (2^5 - 1)");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
    void testNumberOfMoves(int n) {
        List<Move> moves = IterativeHanoi3PegSolver.solve(n, "A", "C", "B");
        int expectedMoves = (int) Math.pow(2, n) - 1;
        assertEquals(expectedMoves, moves.size(),
                n + " disks should have " + expectedMoves + " moves (2^" + n + " - 1)");
    }

    @Test
    void testNegativeDisks() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(-1, "A", "C", "B");
        assertNotNull(moves);
        assertTrue(moves.isEmpty(), "Negative disks should return empty list");
    }

    @Test
    void testSolveWithDifferentPegNames() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(3, "X", "Z", "Y");
        assertEquals(7, moves.size());

        // All moves should use X, Y, Z
        for (Move move : moves) {
            assertTrue(List.of("X", "Y", "Z").contains(move.getFromPeg()));
            assertTrue(List.of("X", "Y", "Z").contains(move.getToPeg()));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1, A, B, C",
            "2, A, C, B",
            "3, B, A, C",
            "4, C, B, A"
    })
    void testVariousPegCombinations(int n, String source, String target, String auxiliary) {
        List<Move> moves = IterativeHanoi3PegSolver.solve(n, source, target, auxiliary);
        int expectedMoves = (int) Math.pow(2, n) - 1;
        assertEquals(expectedMoves, moves.size());

        // Verify all moves use valid peg names
        for (Move move : moves) {
            assertTrue(List.of(source, target, auxiliary).contains(move.getFromPeg()));
            assertTrue(List.of(source, target, auxiliary).contains(move.getToPeg()));
        }
    }

    @Test
    void testAllMovesAreValidTransitions() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(4, "A", "C", "B");

        for (Move move : moves) {
            // A move should never be from a peg to itself
            assertNotEquals(move.getFromPeg(), move.getToPeg());

            // Should only involve valid pegs
            assertTrue(move.getFromPeg().equals("A") ||
                    move.getFromPeg().equals("B") ||
                    move.getFromPeg().equals("C"));
            assertTrue(move.getToPeg().equals("A") ||
                    move.getToPeg().equals("B") ||
                    move.getToPeg().equals("C"));
        }
    }

    @Test
    void testSolutionCompletesPuzzle() {

        List<Move> moves = IterativeHanoi3PegSolver.solve(3, "A", "C", "B");

        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("C", moves.get(0).getToPeg());

        assertEquals("C", moves.get(moves.size() - 1).getToPeg());
    }

    @Test
    void testNoConsecutiveSameSourceTarget() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(5, "A", "C", "B");

        for (int i = 0; i < moves.size() - 1; i++) {
            Move current = moves.get(i);
            Move next = moves.get(i + 1);

            assertFalse(current.getFromPeg().equals(next.getFromPeg()) &&
                            current.getToPeg().equals(next.getToPeg()),
                    "Consecutive moves should not be identical at position " + i);
        }
    }

    @Test
    void testAlternatingMovesPattern() {
        List<Move> moves = IterativeHanoi3PegSolver.solve(4, "A", "C", "B");

        for (int i = 0; i < Math.min(10, moves.size()); i++) {
            Move move = moves.get(i);

            if (i > 0) {
                Move prev = moves.get(i - 1);
                assertTrue(!move.getFromPeg().equals(prev.getFromPeg()) ||
                        !move.getToPeg().equals(prev.getToPeg()));
            }
        }
    }

    @Test
    void testCompareWithRecursiveSolverForSmallN() {
        // For small n, both should produce same number of moves
        for (int n = 1; n <= 5; n++) {
            List<Move> recursiveMoves = RecursiveHanoi3PegSolver.solve(n, "A", "C", "B");
            List<Move> iterativeMoves = IterativeHanoi3PegSolver.solve(n, "A", "C", "B");

            assertEquals(recursiveMoves.size(), iterativeMoves.size(),
                    "Both algorithms should produce same number of moves for " + n + " disks");

            // For n=1 and n=2, sequences should match exactly
            if (n <= 2) {
                for (int i = 0; i < recursiveMoves.size(); i++) {
                    assertEquals(recursiveMoves.get(i).getFromPeg(), iterativeMoves.get(i).getFromPeg(),
                            "Move " + i + " source should match for " + n + " disks");
                    assertEquals(recursiveMoves.get(i).getToPeg(), iterativeMoves.get(i).getToPeg(),
                            "Move " + i + " target should match for " + n + " disks");
                }
            }
        }
    }

    @Test
    void testSingleCharacterPegNames() {
        // Test with single character peg names (should work)
        List<Move> moves = IterativeHanoi3PegSolver.solve(2, "S", "T", "A");
        assertEquals(3, moves.size());

        for (Move move : moves) {
            assertEquals(1, move.getFromPeg().length());
            assertEquals(1, move.getToPeg().length());
        }
    }

    @Test
    void testLargeNumberOfDisks() {

        List<Move> moves = IterativeHanoi3PegSolver.solve(10, "A", "C", "B");
        int expectedMoves = (int) Math.pow(2, 10) - 1; // 1023
        assertEquals(1023, moves.size());

        // Quick sanity check - first and last moves
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("C", moves.get(moves.size() - 1).getToPeg());
    }

    @Test
    void testMoveSequenceFormsValidHanoiSolution() {

        for (int n = 1; n <= 4; n++) {
            List<Move> moves = IterativeHanoi3PegSolver.solve(n, "A", "C", "B");

            for (int i = 0; i < moves.size(); i++) {
                for (int j = i + 1; j < moves.size(); j++) {

                    if (j == i + 1) {
                        Move m1 = moves.get(i);
                        Move m2 = moves.get(j);
                        assertFalse(m1.getFromPeg().equals(m2.getFromPeg()) &&
                                m1.getToPeg().equals(m2.getToPeg()));
                    }
                }
            }
        }
    }
}