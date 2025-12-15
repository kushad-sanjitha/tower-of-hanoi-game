package com.example.hanoi.towerofhanoi.model;

import java.util.HashMap;
import java.util.Map;

public class GameState {
    private Map<String, Peg> pegs = new HashMap<>();
    private int totalDisks;
    private int numberOfPegs;

    public GameState(int totalDisks, int numberOfPegs) {
        this.totalDisks = totalDisks;
        this.numberOfPegs = numberOfPegs;
    }

    public Map<String, Peg> getPegs() {
        return pegs;
    }

    public int getTotalDisks() {
        return totalDisks;
    }

    public int getNumberOfPegs() {
        return numberOfPegs;
    }

    public void addPeg(Peg peg) {
        pegs.put(peg.getName(), peg);
    }

    public Peg getPeg(String name) {
        return pegs.get(name);
    }
}