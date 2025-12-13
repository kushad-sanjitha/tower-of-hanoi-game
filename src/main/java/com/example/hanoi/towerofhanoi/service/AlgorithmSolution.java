package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.model.Move;
import java.util.List;

public record AlgorithmSolution(String algorithmName, List<Move> moves) {
    public AlgorithmSolution(String algorithmName, List<Move> moves) {
        if (moves == null) {
            throw new IllegalArgumentException("Moves list cannot be null");
        }
        this.algorithmName = algorithmName;
        this.moves = List.copyOf(moves);
    }

    public int moveCount() {
        return moves.size();
    }

    @Override
    public String toString() {
        return "AlgorithmSolution{" +
                "algorithmName='" + algorithmName + '\'' +
                ", moveCount=" + moves.size() +
                '}';
    }
}