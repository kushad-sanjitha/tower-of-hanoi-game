package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.AlgorithmType;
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
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertEquals("Recursive 3-Peg Algorithm", solution.algorithmName());
        assertEquals(2, solution.moveCount());
        assertEquals(moves, solution.moves());
        assertEquals(AlgorithmType.RECURSIVE_3PEG, solution.algorithmType());
    }

    @Test
    void constructor_EmptyMoves_Success() {
        List<Move> emptyMoves = Collections.emptyList();
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.ITERATIVE_3PEG, emptyMoves);

        assertEquals("Iterative 3-Peg Algorithm", solution.algorithmName());
        assertEquals(0, solution.moveCount());
        assertTrue(solution.moves().isEmpty());
    }

    @Test
    void constructor_SingleMove_Success() {
        List<Move> singleMove = Collections.singletonList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.DOUBLE_BUFFER_4PEG, singleMove);

        assertEquals("Double Buffer 4-Peg Algorithm", solution.algorithmName());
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
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.FRAME_STEWART_4PEG, moves);

        assertEquals(3, solution.moveCount());
    }

    @Test
    void moveCount_ZeroMoves_Success() {
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, Collections.emptyList());
        assertEquals(0, solution.moveCount());
    }

    @Test
    void algorithmName_NotNull_Success() {
        List<Move> moves = Collections.emptyList();
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);
        assertEquals("Recursive 3-Peg Algorithm", solution.algorithmName());
    }

    @Test
    void moves_ImmutableList_Success() {
        List<Move> originalMoves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, originalMoves);

        List<Move> returnedMoves = solution.moves();
        assertEquals(1, returnedMoves.size());

        try {
            returnedMoves.add(new Move("B", "C"));
            fail("Should not be able to modify returned list");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    void moves_NullList_Failure() {
        assertThrows(IllegalArgumentException.class, () -> {
            new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, null);
        });
    }

    @Test
    void equalsAndHashCode_Success() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "B"));

        AlgorithmSolution solution1 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves2);

        assertEquals(solution1, solution2);
        assertEquals(solution1.hashCode(), solution2.hashCode());
    }

    @Test
    void equals_DifferentAlgorithmType_Failure() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution1 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.ITERATIVE_3PEG, moves);

        assertNotEquals(solution1, solution2);
    }

    @Test
    void equals_DifferentMoves_Failure() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "C"));

        AlgorithmSolution solution1 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves2);

        assertNotEquals(solution1, solution2);
    }

    @Test
    void toString_ContainsAlgorithmName_Success() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        String result = solution.toString();
        assertNotNull(result);
        assertTrue(result.contains("Recursive 3-Peg Algorithm") ||
                result.contains("algorithmName='Recursive 3-Peg Algorithm'"));
    }

    @Test
    void moveCount_LargeList_Success() {
        List<Move> moves = Collections.nCopies(1000, new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertEquals(1000, solution.moveCount());
    }

    @Test
    void constructor_DuplicateMoves_Success() {
        Move move = new Move("A", "B");
        List<Move> moves = Arrays.asList(move, move, move);
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertEquals(3, solution.moveCount());
    }

    @Test
    void algorithmType_Getter_Success() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.FRAME_STEWART_4PEG, moves);

        assertEquals(AlgorithmType.FRAME_STEWART_4PEG, solution.algorithmType());
        assertEquals(4, solution.algorithmType().getRequiredPegs());
        assertTrue(solution.algorithmType().isCompatibleWith(4));
    }

    @Test
    void constructor_WithNullAlgorithmType_Success() {
        // Record constructors allow null for algorithmType
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(null, moves);

        assertNull(solution.algorithmType());
        assertEquals(1, solution.moveCount());
        // algorithmName() will throw NPE when calling getDisplayName() on null
    }

    @Test
    void algorithmName_NullAlgorithmType_ThrowsException() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(null, moves);

        assertThrows(NullPointerException.class, () -> {
            solution.algorithmName(); // Calls algorithmType.getDisplayName() on null
        });
    }

    @Test
    void toString_NullAlgorithmType_ThrowsException() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(null, moves);

        assertThrows(NullPointerException.class, () -> {
            solution.toString(); // Calls algorithmType.getDisplayName() on null
        });
    }

    @Test
    void equals_SameObject_ReturnsTrue() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertTrue(solution.equals(solution)); // Reflexive
    }

    @Test
    void equals_NullObject_ReturnsFalse() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertFalse(solution.equals(null)); // Non-null
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertFalse(solution.equals("Not an AlgorithmSolution")); // Different class
    }

    @Test
    void equals_OneNullAlgorithmType_ReturnsFalse() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution1 = new AlgorithmSolution(null, moves);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        assertFalse(solution1.equals(solution2));
        assertFalse(solution2.equals(solution1));
    }

    @Test
    void equals_BothNullAlgorithmType_SameMoves_ReturnsTrue() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "B"));

        AlgorithmSolution solution1 = new AlgorithmSolution(null, moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution(null, moves2);

        assertEquals(solution1, solution2);
        assertEquals(solution1.hashCode(), solution2.hashCode());
    }

    @Test
    void hashCode_ConsistentWithEquals() {
        List<Move> moves1 = Arrays.asList(new Move("A", "B"));
        List<Move> moves2 = Arrays.asList(new Move("A", "B"));

        AlgorithmSolution solution1 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves1);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves2);

        if (solution1.equals(solution2)) {
            assertEquals(solution1.hashCode(), solution2.hashCode());
        }
    }

    @Test
    void hashCode_DifferentAlgorithmType_DifferentHashCode() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));

        AlgorithmSolution solution1 = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);
        AlgorithmSolution solution2 = new AlgorithmSolution(AlgorithmType.ITERATIVE_3PEG, moves);

        assertNotEquals(solution1.hashCode(), solution2.hashCode());
    }

    @Test
    void toString_FormatTest() {
        List<Move> moves = Arrays.asList(new Move("A", "B"), new Move("B", "C"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);

        String result = solution.toString();
        assertNotNull(result);
        assertTrue(result.contains("Recursive 3-Peg Algorithm"));
        assertTrue(result.contains("2")); // move count
        assertTrue(result.contains("AlgorithmSolution"));
    }

    @Test
    void constructor_UnmodifiableList_CannotModifyOriginal() {
        List<Move> originalList = new java.util.ArrayList<>();
        originalList.add(new Move("A", "B"));

        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, originalList);
        assertEquals(1, solution.moves().size());
        originalList.add(new Move("B", "C"));
        assertEquals(1, solution.moves().size());
    }

    @Test
    void moveCount_AfterListCopy_StillCorrect() {
        List<Move> original = Arrays.asList(new Move("A", "B"), new Move("B", "C"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, original);

        assertEquals(2, solution.moveCount());
        assertEquals(2, solution.moves().size());
    }

    @Test
    void recordComponents_Accessible() {
        List<Move> moves = Arrays.asList(new Move("A", "B"));
        AlgorithmSolution solution = new AlgorithmSolution(AlgorithmType.RECURSIVE_3PEG, moves);
        assertEquals(AlgorithmType.RECURSIVE_3PEG, solution.algorithmType());
        assertEquals(moves, solution.moves());
    }

    @Test
    void algorithmName_AllAlgorithmTypes() {
        for (AlgorithmType algo : AlgorithmType.values()) {
            List<Move> moves = Collections.singletonList(new Move("A", "B"));
            AlgorithmSolution solution = new AlgorithmSolution(algo, moves);

            assertEquals(algo.getDisplayName(), solution.algorithmName());
        }
    }
}