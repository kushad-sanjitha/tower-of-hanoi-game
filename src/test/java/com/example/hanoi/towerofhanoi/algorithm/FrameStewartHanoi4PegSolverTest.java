package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FrameStewartHanoi4PegSolverTest {

    @Test
    void testSolveZeroDisks() {
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(0, "A", "B", "C", "D");
        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void testSolveNegativeDisks() {
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(-3, "A", "B", "C", "D");
        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void testSolveOneDisk() {
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(1, "A", "B", "C", "D");
        assertEquals(1, moves.size());
        assertEquals("A", moves.get(0).getFromPeg());
        assertEquals("B", moves.get(0).getToPeg());
    }

    @Test
    void testSolveFourDisks() {
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(4, "A", "B", "C", "D");
        assertNotNull(moves);
        assertFalse(moves.isEmpty());
    }

    @Test
    void testNullPegNames() {
        assertThrows(IllegalArgumentException.class, () -> FrameStewartHanoi4PegSolver.solve(2, null, "B", "C", "D"));
        assertThrows(IllegalArgumentException.class, () -> FrameStewartHanoi4PegSolver.solve(2, "A", null, "C", "D"));
        assertThrows(IllegalArgumentException.class, () -> FrameStewartHanoi4PegSolver.solve(2, "A", "B", null, "D"));
        assertThrows(IllegalArgumentException.class, () -> FrameStewartHanoi4PegSolver.solve(2, "A", "B", "C", null));
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 5, 10, 20})
    void testOptimalKBranchCoverage(int n) {
        List<Move> moves = FrameStewartHanoi4PegSolver.solve(n, "A", "B", "C", "D");
        assertNotNull(moves);
        assertFalse(moves.isEmpty());
    }

}
