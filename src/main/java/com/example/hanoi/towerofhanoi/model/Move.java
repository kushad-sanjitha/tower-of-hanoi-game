package com.example.hanoi.towerofhanoi.model;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return Objects.equals(fromPeg, move.fromPeg) &&
                Objects.equals(toPeg, move.toPeg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromPeg, toPeg);
    }
}