package com.example.hanoi.towerofhanoi.algorithm;

import com.example.hanoi.towerofhanoi.model.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class IterativeHanoi3PegSolver {

    public static List<Move> solve(int n, String source, String target, String auxiliary) {
        List<Move> moves = new ArrayList<>();
        if (n <= 0) return moves;

        Stack<Integer>[] pegs = new Stack[3];
        for (int i = 0; i < 3; i++) pegs[i] = new Stack<>();
        for (int i = n; i >= 1; i--) pegs[0].push(i);

        char[] pegNames;
        if (n % 2 == 0) {
            pegNames = new char[]{
                    source.charAt(0),
                    target.charAt(0),
                    auxiliary.charAt(0)
            };
        } else {
            // Odd number of disks: normal order
            pegNames = new char[]{
                    source.charAt(0),
                    auxiliary.charAt(0),
                    target.charAt(0)
            };
        }

        int totalMoves = (int) Math.pow(2, n) - 1;

        for (int i = 1; i <= totalMoves; i++) {
            if (i % 3 == 1) {
                moveDisk(pegs, pegNames, 0, 2, moves);
            } else if (i % 3 == 2) {
                moveDisk(pegs, pegNames, 0, 1, moves);
            } else {
                moveDisk(pegs, pegNames, 1, 2, moves);
            }
        }

        return moves;
    }

    private static void moveDisk(Stack<Integer>[] pegs, char[] pegNames,
                                 int from, int to, List<Move> moves) {
        if (pegs[from].isEmpty() && pegs[to].isEmpty()) return;

        if (pegs[from].isEmpty()) {
            int disk = pegs[to].pop();
            pegs[from].push(disk);
            moves.add(new Move(String.valueOf(pegNames[to]),
                    String.valueOf(pegNames[from])));
        } else if (pegs[to].isEmpty()) {
            int disk = pegs[from].pop();
            pegs[to].push(disk);
            moves.add(new Move(String.valueOf(pegNames[from]),
                    String.valueOf(pegNames[to])));
        } else if (pegs[from].peek() < pegs[to].peek()) {
            int disk = pegs[from].pop();
            pegs[to].push(disk);
            moves.add(new Move(String.valueOf(pegNames[from]),
                    String.valueOf(pegNames[to])));
        } else {
            int disk = pegs[to].pop();
            pegs[from].push(disk);
            moves.add(new Move(String.valueOf(pegNames[to]),
                    String.valueOf(pegNames[from])));
        }
    }
}