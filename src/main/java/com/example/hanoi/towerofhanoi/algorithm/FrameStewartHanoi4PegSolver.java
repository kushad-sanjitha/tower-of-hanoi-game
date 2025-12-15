package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;

import java.util.ArrayList;
import java.util.List;

public class FrameStewartHanoi4PegSolver {

    public static List<Move> solve(int n, String source, String target, String aux1, String aux2) {
        if (source == null || target == null || aux1 == null || aux2 == null) {
            throw new IllegalArgumentException("Peg names cannot be null");
        }

        List<Move> moves = new ArrayList<>();
        if (n <= 0) return moves;

        frameStewartRecursive(n, source, target, aux1, aux2, moves);
        return moves;
    }

    private static void frameStewartRecursive(int n, String source, String target,
                                              String aux1, String aux2, List<Move> moves) {
        if (n == 0) return;

        if (n == 1) {
            moves.add(new Move(source, target));
            return;
        }

        int k = calculateOptimalK(n);

        frameStewartRecursive(k, source, aux1, target, aux2, moves);

        hanoi3PegRecursive(n - k, source, target, aux2, moves);

        frameStewartRecursive(k, aux1, target, source, aux2, moves);
    }

    private static void hanoi3PegRecursive(int n, String source, String target,
                                           String auxiliary, List<Move> moves) {
        if (n == 0) return;

        hanoi3PegRecursive(n - 1, source, auxiliary, target, moves);
        moves.add(new Move(source, target));
        hanoi3PegRecursive(n - 1, auxiliary, target, source, moves);
    }

    private static int calculateOptimalK(int n) {
        if (n <= 3) return 1;
        if (n <= 7) return 2;
        if (n <= 15) return 3;
        return (int) Math.floor(n - Math.sqrt(2 * n + 1) + 1);
    }
}