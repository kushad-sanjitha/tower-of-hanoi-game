package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import java.util.ArrayList;
import java.util.List;

public class DoubleBufferHanoi4PegSolver {

    public static List<Move> solve(int n, String source, String target,
                                   String buffer1, String buffer2) {
        if (source == null || target == null || buffer1 == null || buffer2 == null) {
            throw new IllegalArgumentException("Peg names cannot be null");
        }

        List<Move> moves = new ArrayList<>();
        if (n <= 0) return moves;

        solveRecursive(n, source, target, buffer1, buffer2, moves);
        return moves;
    }

    private static void solveRecursive(int n, String source, String target,
                                       String buffer1, String buffer2, List<Move> moves) {
        if (n == 0) return;

        if (n == 1) {
            moves.add(new Move(source, target));
            return;
        }

        if (n == 2) {
            moves.add(new Move(source, buffer1));
            moves.add(new Move(source, target));
            moves.add(new Move(buffer1, target));
            return;
        }

        solveRecursive(n - 2, source, buffer1, target, buffer2, moves);

        moves.add(new Move(source, buffer2));

        moves.add(new Move(source, target));

        moves.add(new Move(buffer2, target));

        solveRecursive(n - 2, buffer1, target, source, buffer2, moves);
    }
}