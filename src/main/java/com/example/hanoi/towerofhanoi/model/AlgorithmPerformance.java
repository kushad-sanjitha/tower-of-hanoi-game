package com.example.hanoi.towerofhanoi.model;

import java.time.LocalDateTime;

public class AlgorithmPerformance {
    private int id;
    private String algorithmName;
    private int diskCount;
    private int pegCount;
    private int moveCount;
    private double executionTimeMs;
    private LocalDateTime timestamp;

    public AlgorithmPerformance() {}

    public AlgorithmPerformance(String algorithmName, int diskCount, int pegCount,
                                int moveCount, double executionTimeMs) {
        this.algorithmName = algorithmName;
        this.diskCount = diskCount;
        this.pegCount = pegCount;
        this.moveCount = moveCount;
        this.executionTimeMs = executionTimeMs;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAlgorithmName() { return algorithmName; }
    public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }

    public int getDiskCount() { return diskCount; }
    public void setDiskCount(int diskCount) { this.diskCount = diskCount; }

    public int getPegCount() { return pegCount; }
    public void setPegCount(int pegCount) { this.pegCount = pegCount; }

    public int getMoveCount() { return moveCount; }
    public void setMoveCount(int moveCount) { this.moveCount = moveCount; }

    public double getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(double executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}