package com.example.hanoi.towerofhanoi.model;

public class Move {
    private String fromPeg;
    private String toPeg;

    public Move(String fromPeg, String toPeg) {
        this.fromPeg = fromPeg;
        this.toPeg = toPeg;
    }

    public String getFromPeg() {
        return fromPeg;
    }

    public String getToPeg() {
        return toPeg;
    }

    @Override
    public String toString() {
        return fromPeg + " -> " + toPeg;
    }
}