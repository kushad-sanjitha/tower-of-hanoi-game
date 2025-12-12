package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;

import java.util.ArrayList;
import java.util.List;

public class Hanoi4PegSolver {

    public static List<Move> solve(int n, String source, String target, String aux1, String aux2) {
        if (source == null || target == null || aux1 == null || aux2 == null) {
            throw new IllegalArgumentException("Peg names cannot be null");
        }

        List<Move> moves = new ArrayList<>();
        if (n <= 0) return moves;

        solveRecursive(n, source, target, aux1, aux2, moves);
        return moves;
    }

    private static void solveRecursive(int n, String source, String target, String aux1, String aux2, List<Move> moves) {
        if (n == 0) return;
        if (n == 1) {
            moves.add(new Move(source, target));
            return;
        }

        int k = n - (int) Math.round(Math.sqrt(2 * n + 1)) + 1;
        solveRecursive(k, source, aux1, aux2, target, moves);
        moves.addAll(Hanoi3PegSolver.solve(n - k, source, target, aux2));
        solveRecursive(k, aux1, target, source, aux2, moves);
    }
}
