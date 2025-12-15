package com.example.hanoi.towerofhanoi.enums;

public enum GameStatus {
    // Optimal solution messages
    OPTIMAL_SOLUTION_LABEL("🏆 PERFECT! Optimal solution: %d moves"),
    OPTIMAL_SOLUTION_TITLE("CONGRATULATIONS! 🎉"),
    OPTIMAL_SOLUTION_HEADER("YOU WIN! Perfect Solution Found"),
    OPTIMAL_SOLUTION_CONTENT("You found the optimal solution!\nMoves: %d\nYou've mastered the Tower of Hanoi!"),

    // Non-optimal solution messages
    NON_OPTIMAL_SOLUTION_LABEL("❌ FAILED! Solved in %d moves (Optimal: %d)"),
    NON_OPTIMAL_SOLUTION_TITLE("GAME FAILED ❌"),
    NON_OPTIMAL_SOLUTION_HEADER("Solution found, but not optimal"),
    NON_OPTIMAL_SOLUTION_CONTENT("Your moves solved the puzzle ✓\nBut you guessed %d moves\nOptimal solution is %d moves\n\n❌ You FAILED to find the optimal solution!"),

    // Algorithm completion messages
    ALGORITHM_COMPLETED_LABEL("Algorithm completed in %d moves"),
    ALGORITHM_COMPLETED_TITLE("Algorithm Solution"),

    // Animation messages
    ANIMATION_STOPPED("Animation stopped - started new game"),
    ANIMATION_STOPPED_TEXT("[Animation stopped]\n"),

    // Game start messages
    GAME_STARTED("Game started! Move all %d disks from A to %s"),
    ALL_DISKS_ON_PEG_A("All %d disks are on Peg A"),
    NO_GAME_ACTIVE("No game active"),

    // Status messages
    CLICK_TO_BEGIN("Click 'Start New Game' to begin"),
    ALGORITHM_ANIMATION_STOPPED("Algorithm animation stopped");

    private final String message;

    GameStatus(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getFormattedMessage(Object... args) {
        return String.format(message, args);
    }
}