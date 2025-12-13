package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.ErrorType;

public class ValidationResult {
    private boolean isValid;
    private String message;
    private ErrorType errorType;

    // Getters and setters
    public boolean isValid() { return isValid; }
    public void setValid(boolean valid) { isValid = valid; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public ErrorType getErrorType() { return errorType; }
    public void setErrorType(ErrorType errorType) { this.errorType = errorType; }
}