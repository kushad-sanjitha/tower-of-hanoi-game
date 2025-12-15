package com.example.hanoi.towerofhanoi.rules;

import com.example.hanoi.towerofhanoi.model.Disk;
import com.example.hanoi.towerofhanoi.model.Peg;
import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;

public class MoveValidator {

    public void validateMove(Peg source, Peg target) {

        if (source.isEmpty()) {
            throw new InvalidMoveException("Source peg is empty");
        }

        Disk movingDisk = source.peek();

        if (!target.isEmpty() && target.peek().getSize() < movingDisk.getSize()) {
            throw new InvalidMoveException(
                    "Invalid move: Cannot place larger disk (" + movingDisk.getSize() + ") on smaller disk (" + target.peek().getSize() + ")."
            );
        }
    }
}
