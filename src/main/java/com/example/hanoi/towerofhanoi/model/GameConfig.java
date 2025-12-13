package com.example.hanoi.towerofhanoi.model;

public class GameConfig {
    private final String playerName;
    private final int diskCount;
    private final int pegCount;

    public GameConfig(String playerName, int diskCount, int pegCount) {
        this.playerName = playerName;
        this.diskCount = diskCount;
        this.pegCount = pegCount;
    }

    public String getPlayerName() { return playerName; }
    public int getDiskCount() { return diskCount; }
    public int getPegCount() { return pegCount; }
}