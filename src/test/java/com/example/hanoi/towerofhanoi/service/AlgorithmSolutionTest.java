package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.model.Move;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AlgorithmSolutionTest {
    @Test
    void constructorAndGetters_Success() {
        List<Move> moves = Arrays.asList(new Move("A", "B"), new Move("A", "C"));
        AlgorithmSolution solution = new AlgorithmSolution("Test Algorithm", moves);

        assertEquals("Test Algorithm", solution.algorithmName()); // Changed from getAlgorithmName()
        assertEquals(2, solution.moveCount()); // Changed from getMoveCount()
        assertEquals(moves, solution.moves()); // Changed from getMoves()
    }

    @Test
    void constructor_EmptyMoves_Success() {
        List<Move> emptyMoves = Collections.emptyList();
        AlgorithmSolution solution = new AlgorithmSolution("Empty Algorithm", emptyMoves);

        assertEquals("Empty Algorithm", solution.algorithmName());
        assertEquals(0, solution.moveCount());
        assertTrue(solution.moves().isEmpty());
    }

    @Test
    void constructor_SingleMove_Success() {
        List<Move> singleMove = Collections.singletonList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution("Single Move", singleMove);

        assertEquals("Single Move", solution.algorithmName());
        assertEquals(1, solution.moveCount());
        assertEquals(1, solution.moves().size());
    }

    @Test
    void moveCount_MultipleMoves_Success() {
        List<Move> moves = Arrays.asList(
                new Move("A", "B"),
                new Move("A", "C"),
                new Move("B", "C")
        );
        AlgorithmSolution solution = new AlgorithmSolution("Three Moves", moves);

        assertEquals(3, solution.moveCount());
    }

    @Test
    void moveCount_ZeroMoves_Success() {
        AlgorithmSolution solution = new AlgorithmSolution("No Moves", Collections.emptyList());
        assertEquals(0, solution.moveCount());
    }

    @Test
    void algorithmName_NullName_Failure() {
        List<Move> moves = Collections.emptyList();
        AlgorithmSolution solution = new AlgorithmSolution(null, moves);
        assertNull(solution.algorithmName());
    }

    @Test
    void algorithmName_EmptyName_Success() {
        List<Move> moves = Collections.emptyList();
        AlgorithmSolution solution = new AlgorithmSolution("", moves);
        assertEquals("", solution.algorithmName());
    }

    @Test
    void moves_ImmutableList_Success() {
        List<Move> originalMoves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution("Test", originalMoves);

        List<Move> returnedMoves = solution.moves();
        assertEquals(1, returnedMoves.size());

        try {
            returnedMoves.add(new Move("B", "C"));
            fail("Should not be able to modify returned list");
        } catch (UnsupportedOperationException e) {
        }
    }

    @Test
    void moves_NullList_Failure() {
        assertThrows(IllegalArgumentException.class, () -> {
            new AlgorithmSolution("Test", null);
        });
    }

    @Test
    void equalsAndHashCode_Success() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "B"));

        AlgorithmSolution solution1 = new AlgorithmSolution("Algo", moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution("Algo", moves2);

        assertEquals(solution1, solution2);
        assertEquals(solution1.hashCode(), solution2.hashCode());
    }

    @Test
    void equals_DifferentAlgorithmName_Failure() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution1 = new AlgorithmSolution("Algo1", moves);
        AlgorithmSolution solution2 = new AlgorithmSolution("Algo2", moves);

        assertNotEquals(solution1, solution2);
    }

    @Test
    void equals_DifferentMoves_Failure() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "C"));

        AlgorithmSolution solution1 = new AlgorithmSolution("Algo", moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution("Algo", moves2);

        assertNotEquals(solution1, solution2);
    }

    @Test
    void toString_ContainsAlgorithmName_Success() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution("Test Algorithm", moves);

        String result = solution.toString();
        assertNotNull(result);
        assertTrue(result.contains("Test Algorithm") || result.contains("algorithmName='Test Algorithm'"));
    }

    @Test
    void moveCount_LargeList_Success() {
        List<Move> moves = Collections.nCopies(1000, new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution("Large", moves);

        assertEquals(1000, solution.moveCount());
    }

    @Test
    void constructor_DuplicateMoves_Success() {
        Move move = new Move("A", "B");
        List<Move> moves = Arrays.asList(move, move, move);
        AlgorithmSolution solution = new AlgorithmSolution("Duplicates", moves);

        assertEquals(3, solution.moveCount());
    }
}