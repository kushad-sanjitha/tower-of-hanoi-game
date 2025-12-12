package com.example.hanoi.towerofhanoi.engine;

import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.GameState;
import com.example.hanoi.towerofhanoi.model.Peg;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FinalStateCheckerTest {

    private FinalStateChecker checker;
    private GameState state;
    private Peg pegA;
    private Peg pegB;

    @BeforeEach
    void setup() {
        checker = new FinalStateChecker();
        state = new GameState(3, 2);
        pegA = new Peg("A");
        pegB = new Peg("B");
        state.addPeg(pegA);
        state.addPeg(pegB);
    }

    @Test
    void testSolvedHappyPath() {
        // All disks correctly on target peg B
        pegB.push(new Disk(3));
        pegB.push(new Disk(2));
        pegB.push(new Disk(1));

        assertTrue(checker.isSolved(state, "B", 3));
    }

    @Test
    void testNotSolvedEmptyPeg() {
        // Target peg is empty
        assertFalse(checker.isSolved(state, "B", 3));
    }

    @Test
    void testNotSolvedWrongNumberOfDisks() {
        pegB.push(new Disk(3));
        pegB.push(new Disk(2)); // missing disk 1
        assertFalse(checker.isSolved(state, "B", 3));
    }

    @Test
    void testNotSolvedWrongOrder() {
        // Larger disk on top of smaller
        pegB.push(new Disk(2));
        pegB.push(new Disk(3));
        pegB.push(new Disk(1));

        assertFalse(checker.isSolved(state, "B", 3));
    }

    @Test
    void testNotSolvedPegDoesNotExist() {
        assertFalse(checker.isSolved(state, "Z", 3));
    }
}
