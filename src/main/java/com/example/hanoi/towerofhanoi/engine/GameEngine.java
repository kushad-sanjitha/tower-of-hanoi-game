package com.example.hanoi.towerofhanoi.engine;

import com.example.hanoi.towerofhanoi.model.GameState;
import com.example.hanoi.towerofhanoi.model.Move;
import com.example.hanoi.towerofhanoi.model.Peg;
import com.example.hanoi.towerofhanoi.rules.MoveValidator;

import java.util.List;

public class GameEngine {

    private final MoveValidator validator = new MoveValidator();

    public void applyMoves(GameState state, List<Move> moves) {

        for (Move move : moves) {
            executeSingleMove(state, move);
        }
    }

    public void executeSingleMove(GameState state, Move move) {

        Peg source = state.getPeg(move.getFromPeg());
        Peg target = state.getPeg(move.getToPeg());

        validator.validateMove(source, target);

        target.push(source.pop());
    }
}