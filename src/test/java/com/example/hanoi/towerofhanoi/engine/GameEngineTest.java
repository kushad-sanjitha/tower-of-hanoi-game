package com.example.hanoi.towerofhanoi.engine;

import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.GameState;
import com.example.hanoi.towerofhanoi.model.Move;
import com.example.hanoi.towerofhanoi.model.Peg;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    private GameEngine engine;
    private GameState state;
    private Peg pegA;
    private Peg pegB;

    @BeforeEach
    void setup() {
        engine = new GameEngine();
        state = new GameState(2, 2);
        pegA = new Peg("A");
        pegB = new Peg("B");
        state.addPeg(pegA);
        state.addPeg(pegB);

        // Disks on A: largest at bottom
        pegA.push(new Disk(2));
        pegA.push(new Disk(1));
    }

    @Test
    void testExecuteSingleMoveValid() {
        Move move = new Move("A", "B");
        assertDoesNotThrow(() -> engine.executeSingleMove(state, move));
        assertEquals(1, pegA.getStack().size());
        assertEquals(1, pegB.getStack().peek().getSize());
    }

    @Test
    void testExecuteSingleMoveInvalid() {
        // Move smaller disk to B first
        engine.executeSingleMove(state, new Move("A", "B"));

        // Now try to move bigger disk onto smaller → INVALID
        Move illegalMove = new Move("A", "B");
        assertThrows(InvalidMoveException.class,
                () -> engine.executeSingleMove(state, illegalMove));
    }

    @Test
    void testApplyMovesAllValid() {
        Move m1 = new Move("A", "B");
        Move m2 = new Move("A", "B"); // second move is invalid, fix order
        Move m3 = new Move("B", "A"); // valid back

        // Only first move valid, expect exception on second move
        List<Move> moves = List.of(m1, m2, m3);
        assertThrows(InvalidMoveException.class, () -> engine.applyMoves(state, moves));

        // Peg states after first move
        assertEquals(1, pegA.getStack().size());
        assertEquals(1, pegB.getStack().size());
    }

    @Test
    void testApplyMovesAllValidSequence() {
        // Clear second disk from pegA for this sequence
        Peg pegC = new Peg("C");
        state.addPeg(pegC);
        Move m1 = new Move("A", "C");
        Move m2 = new Move("A", "B");
        Move m3 = new Move("C", "B");

        List<Move> moves = List.of(m1, m2, m3);
        assertDoesNotThrow(() -> engine.applyMoves(state, moves));

        // Verify final peg states
        assertTrue(pegA.getStack().isEmpty());
        assertEquals(2, pegB.getStack().size());
        assertTrue(pegC.getStack().isEmpty());
    }
}
