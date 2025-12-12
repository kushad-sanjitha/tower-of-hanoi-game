package com.example.hanoi.towerofhanoi.rules;

import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.Peg;

public class MoveValidator {

    public void validateMove(Peg source, Peg target) {

        if (source.isEmpty()) {
            throw new InvalidMoveException("Source peg is empty. No disk to move.");
        }

        Disk movingDisk = source.peek();

        if (target.isEmpty()) {
            return;
        }

        Disk targetTop = target.peek();

        if (movingDisk.getSize() > targetTop.getSize()) {
            throw new InvalidMoveException(
                    "Invalid move: Cannot place larger disk ("
                            + movingDisk.getSize() + ") on smaller disk ("
                            + targetTop.getSize() + ")."
            );
        }
    }
}