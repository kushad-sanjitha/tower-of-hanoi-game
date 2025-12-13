package com.example.hanoi.towerofhanoi.enums;

public enum AlgorithmType {
    RECURSIVE_3PEG("Recursive 3-Peg Algorithm", 3),
    ITERATIVE_3PEG("Iterative 3-Peg Algorithm", 3),
    DOUBLE_BUFFER_4PEG("Double Buffer 4-Peg Algorithm", 4),
    FRAME_STEWART_4PEG("Frame-Stewart 4-Peg Algorithm", 4);

    private final String displayName;
    private final int requiredPegs;

    AlgorithmType(String displayName, int requiredPegs) {
        this.displayName = displayName;
        this.requiredPegs = requiredPegs;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRequiredPegs() {
        return requiredPegs;
    }

    public boolean isCompatibleWith(int pegCount) {
        return this.requiredPegs == pegCount;
    }

    public static AlgorithmType fromString(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Algorithm name cannot be null");
        }

        try {
            return AlgorithmType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown algorithm type: " + name);
        }
    }
}