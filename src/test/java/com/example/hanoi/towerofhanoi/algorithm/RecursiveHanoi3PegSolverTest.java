package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecursiveHanoi3PegSolverTest {

    @Test
    void testSolveZeroDisks() {
        List<Move> moves = RecursiveHanoi3PegSolver.solve(0, "A", "B", "C");
        assertNotNull(moves);
        assertTrue(moves.isEmpty(), "0 disks should return empty move list");
    }

    @Test
    void testSolveNegativeDisks() {
        List<Move> moves = RecursiveHanoi3PegSolver.solve(-5, "A", "B", "C");
        assertNotNull(moves);
        assertTrue(moves.isEmpty(), "Negative disks should return empty move list");
    }

    @Test
    void testSolveOneDisk() {
        List<Move> moves = RecursiveHanoi3PegSolver.solve(1, "A", "B", "C");
        assertEquals(1, moves.size());
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("B", moves.get(0).getToPeg());
    }

    @Test
    void testSolveThreeDisks() {
        List<Move> moves = RecursiveHanoi3PegSolver.solve(3, "A", "B", "C");
        assertEquals(7, moves.size(), "3 disks should have 7 moves (2^n-1)");

        // Verify full sequence (optional but safe)
        String[][] expected = {
                {"A","B"}, {"A","C"}, {"B","C"},
                {"A","B"}, {"C","A"}, {"C","B"}, {"A","B"}
        };

        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i][0], moves.get(i).getFromPeg());
            assertEquals(expected[i][1], moves.get(i).getToPeg());
        }
    }

    @Test
    void testNullPegNames() {
        assertThrows(IllegalArgumentException.class, () -> RecursiveHanoi3PegSolver.solve(2, null, "B", "C"));
        assertThrows(IllegalArgumentException.class, () -> RecursiveHanoi3PegSolver.solve(2, "A", null, "C"));
        assertThrows(IllegalArgumentException.class, () -> RecursiveHanoi3PegSolver.solve(2, "A", "B", null));
    }
}
