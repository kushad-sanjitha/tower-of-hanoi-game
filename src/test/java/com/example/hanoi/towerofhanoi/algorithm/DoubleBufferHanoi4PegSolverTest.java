package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DoubleBufferHanoi4PegSolverTest {

    @Test
    void testSolveZeroDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(0, "A", "D", "B", "C");
        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void testSolveOneDisk() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(1, "A", "D", "B", "C");
        assertEquals(1, moves.size());
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("D", moves.get(0).getToPeg());
    }

    @Test
    void testSolveTwoDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(2, "A", "D", "B", "C");
        assertEquals(3, moves.size());

        // Should be: A→B, A→D, B→D
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("B", moves.get(0).getToPeg());

        assertEquals("A", moves.get(1).getFromPeg());
        assertEquals("D", moves.get(1).getToPeg());

        assertEquals("B", moves.get(2).getFromPeg());
        assertEquals("D", moves.get(2).getToPeg());
    }

    @Test
    void testSolveThreeDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(3, "A", "D", "B", "C");
        // For 3 disks: f(3) = 2*f(1) + 3 = 2*1 + 3 = 5
        assertEquals(5, moves.size());

        // Verify all moves are valid
        for (Move move : moves) {
            assertNotNull(move.getFromPeg());
            assertNotNull(move.getToPeg());
            assertNotEquals(move.getFromPeg(), move.getToPeg());
        }
    }

    @Test
    void testSolveFourDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(4, "A", "D", "B", "C");
        assertEquals(9, moves.size());
    }

    @Test
    void testSolveFiveDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(5, "A", "D", "B", "C");
        assertEquals(13, moves.size());
    }

    @Test
    void testSolveSixDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(6, "A", "D", "B", "C");
        assertEquals(21, moves.size());
    }

    @Test
    void testNullParameters() {
        assertThrows(IllegalArgumentException.class,
                () -> DoubleBufferHanoi4PegSolver.solve(3, null, "D", "B", "C"));
        assertThrows(IllegalArgumentException.class,
                () -> DoubleBufferHanoi4PegSolver.solve(3, "A", null, "B", "C"));
        assertThrows(IllegalArgumentException.class,
                () -> DoubleBufferHanoi4PegSolver.solve(3, "A", "D", null, "C"));
        assertThrows(IllegalArgumentException.class,
                () -> DoubleBufferHanoi4PegSolver.solve(3, "A", "D", "B", null));
    }

    @Test
    void testNegativeDisks() {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(-2, "A", "D", "B", "C");
        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "1, A, D, B, C",
            "2, A, C, B, D",
            "3, B, D, A, C",
            "4, C, A, B, D"
    })
    void testDifferentPegConfigurations(int n, String source, String target,
                                        String buffer1, String buffer2) {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(n, source, target, buffer1, buffer2);
        assertNotNull(moves);

        for (Move move : moves) {
            assertTrue(List.of(source, target, buffer1, buffer2).contains(move.getFromPeg()));
            assertTrue(List.of(source, target, buffer1, buffer2).contains(move.getToPeg()));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
    void testMoveCountFormula(int n) {
        List<Move> moves = DoubleBufferHanoi4PegSolver.solve(n, "A", "D", "B", "C");


        int expected = calculateExpectedMoves(n);

        assertEquals(expected, moves.size(),
                "Double-buffer should produce " + expected + " moves for " + n + " disks. Got: " + moves.size());
    }

    private int calculateExpectedMoves(int n) {
        if (n <= 0) return 0;
        if (n == 1) return 1;
        if (n == 2) return 3;

        int[] dp = new int[n + 1];
        dp[0] = 0;
        dp[1] = 1;
        dp[2] = 3;

        for (int i = 3; i <= n; i++) {
            dp[i] = 2 * dp[i - 2] + 3;
        }

        return dp[n];
    }

    @Test
    void testExpectedMoveCounts() {
        // Test specific expected values
        assertEquals(1, calculateExpectedMoves(1));
        assertEquals(3, calculateExpectedMoves(2));
        assertEquals(5, calculateExpectedMoves(3));  // 2*1 + 3 = 5
        assertEquals(9, calculateExpectedMoves(4));  // 2*3 + 3 = 9
        assertEquals(13, calculateExpectedMoves(5)); // 2*5 + 3 = 13
        assertEquals(21, calculateExpectedMoves(6)); // 2*9 + 3 = 21
        assertEquals(29, calculateExpectedMoves(7)); // 2*13 + 3 = 29
        assertEquals(45, calculateExpectedMoves(8)); // 2*21 + 3 = 45
    }
}