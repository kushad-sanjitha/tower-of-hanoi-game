package com.example.hanoi.towerofhanoi.model;

import java.time.LocalDateTime;

public class PlayerScore {
    private int id;
    private String playerName;
    private int diskCount;
    private int pegCount;
    private int moveCount;
    private boolean isOptimal;
    private LocalDateTime timestamp;
    private long gameDurationMs;

    public PlayerScore() {}

    public PlayerScore(String playerName, int diskCount, int pegCount,
                       int moveCount, boolean isOptimal, long gameDurationMs) {
        this.playerName = playerName;
        this.diskCount = diskCount;
        this.pegCount = pegCount;
        this.moveCount = moveCount;
        this.isOptimal = isOptimal;
        this.gameDurationMs = gameDurationMs;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public int getDiskCount() { return diskCount; }
    public void setDiskCount(int diskCount) { this.diskCount = diskCount; }

    public int getPegCount() { return pegCount; }
    public void setPegCount(int pegCount) { this.pegCount = pegCount; }

    public int getMoveCount() { return moveCount; }
    public void setMoveCount(int moveCount) { this.moveCount = moveCount; }

    public boolean isOptimal() { return isOptimal; }
    public void setOptimal(boolean optimal) { isOptimal = optimal; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public long getGameDurationMs() { return gameDurationMs; }
    public void setGameDurationMs(long gameDurationMs) { this.gameDurationMs = gameDurationMs; }
}