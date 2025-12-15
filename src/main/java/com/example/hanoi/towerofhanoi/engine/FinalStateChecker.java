package com.example.hanoi.towerofhanoi.engine;

import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.GameState;
import com.example.hanoi.towerofhanoi.model.Peg;

import java.util.Deque;
import java.util.Iterator;

public class FinalStateChecker {
    public boolean isSolved(GameState state, String targetPegName, int numDisks) {

        Peg targetPeg = state.getPeg(targetPegName);
        if (targetPeg == null) return false;

        Deque<Disk> stack = targetPeg.getStack();

        if (stack.size() != numDisks) return false;

        int expectedSize = 1;


        for (Disk disk : stack) {
            if (disk.getSize() != expectedSize) {
                return false;
            }
            expectedSize++;
        }

        return true;
    }
}