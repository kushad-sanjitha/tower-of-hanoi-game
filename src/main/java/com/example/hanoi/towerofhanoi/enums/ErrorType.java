package com.example.hanoi.towerofhanoi.enums;

public enum ErrorType {
    WRONG_MOVE_COUNT("Wrong Move Count",
            "Incorrect! The optimal number of moves is %d"),

    MOVE_COUNT_MISMATCH("Move Count Mismatch",
            "Sequence has %d moves, but you guessed %d"),

    INVALID_MOVE("Invalid Move",
            "Invalid move: %s"),

    INCOMPLETE_SOLUTION("Incomplete Solution",
            "Moves are valid but don't solve the puzzle."),

    VALIDATION_ERROR("Validation Error",
            "Error validating moves: %s");

    private final String title;
    private final String messageTemplate;

    ErrorType(String title, String messageTemplate) {
        this.title = title;
        this.messageTemplate = messageTemplate;
    }

    public String getTitle() {
        return title;
    }

    public String getMessageTemplate() {
        return messageTemplate;
    }

    public String getFormattedMessage(Object... args) {
        return String.format(messageTemplate, args);
    }
}