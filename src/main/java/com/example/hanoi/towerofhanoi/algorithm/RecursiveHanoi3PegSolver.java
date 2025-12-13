package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;

import java.util.ArrayList;
import java.util.List;

public class RecursiveHanoi3PegSolver {

    public static List<Move> solve(int n, String source, String target, String auxiliary) {
        if (source == null || target == null || auxiliary == null) {
            throw new IllegalArgumentException("Peg names cannot be null");
        }

        List<Move> moves = new ArrayList<>();
        if (n <= 0) return moves;

        solveRecursive(n, source, target, auxiliary, moves);
        return moves;
    }

    private static void solveRecursive(int n, String source, String target, String auxiliary, List<Move> moves) {
        if (n == 0) return;

        solveRecursive(n - 1, source, auxiliary, target, moves);
        moves.add(new Move(source, target));
        solveRecursive(n - 1, auxiliary, target, source, moves);
    }
}
