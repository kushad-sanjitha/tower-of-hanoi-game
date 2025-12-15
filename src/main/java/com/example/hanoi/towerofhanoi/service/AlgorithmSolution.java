package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.AlgorithmType;
import com.example.hanoi.towerofhanoi.model.Move;
import java.util.List;

public record AlgorithmSolution(AlgorithmType algorithmType, List<Move> moves) {
    public AlgorithmSolution(AlgorithmType algorithmType, List<Move> moves) {
        if (moves == null) {
            throw new IllegalArgumentException("Moves list cannot be null");
        }
        this.algorithmType = algorithmType;
        this.moves = List.copyOf(moves);
    }

    public int moveCount() {
        return moves.size();
    }

    public String algorithmName() {
        return algorithmType.getDisplayName();
    }

    @Override
    public String toString() {
        return "AlgorithmSolution{" +
                "algorithmName='" + algorithmType.getDisplayName() + '\'' +
                ", moveCount=" + moves.size() +
                '}';
    }
}