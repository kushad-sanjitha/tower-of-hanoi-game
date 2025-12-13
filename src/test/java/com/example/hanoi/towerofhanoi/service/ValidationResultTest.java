package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.enums.ErrorType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationResultTest {
    @Test
    void constructorAndGetters_Success() {
        ValidationResult result = new ValidationResult();
        assertFalse(result.isValid());
        assertNull(result.getMessage());
        assertNull(result.getErrorType());
    }

    @Test
    void settersAndGetters_Success() {
        ValidationResult result = new ValidationResult();
        result.setValid(true);
        result.setMessage("Success");
        result.setErrorType(ErrorType.VALIDATION_ERROR);

        assertTrue(result.isValid());
        assertEquals("Success", result.getMessage());
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
    }

    @Test
    void isValid_DefaultFalse_Failure() {
        ValidationResult result = new ValidationResult();
        assertFalse(result.isValid());
    }

    @Test
    void getMessage_DefaultNull_Failure() {
        ValidationResult result = new ValidationResult();
        assertNull(result.getMessage());
    }

    @Test
    void getErrorType_DefaultNull_Failure() {
        ValidationResult result = new ValidationResult();
        assertNull(result.getErrorType());
    }

    @Test
    void setValid_True_Success() {
        ValidationResult result = new ValidationResult();
        result.setValid(true);
        assertTrue(result.isValid());
    }

    @Test
    void setValid_False_Success() {
        ValidationResult result = new ValidationResult();
        result.setValid(true);
        result.setValid(false);
        assertFalse(result.isValid());
    }

    @Test
    void setMessage_Null_Success() {
        ValidationResult result = new ValidationResult();
        result.setMessage("Test");
        result.setMessage(null);
        assertNull(result.getMessage());
    }

    @Test
    void setMessage_Empty_Success() {
        ValidationResult result = new ValidationResult();
        result.setMessage("");
        assertEquals("", result.getMessage());
    }

    @Test
    void setErrorType_Null_Success() {
        ValidationResult result = new ValidationResult();
        result.setErrorType(ErrorType.INVALID_MOVE);
        result.setErrorType(null);
        assertNull(result.getErrorType());
    }

    @Test
    void setErrorType_AllTypes_Success() {
        ValidationResult result = new ValidationResult();

        result.setErrorType(ErrorType.WRONG_MOVE_COUNT);
        assertEquals(ErrorType.WRONG_MOVE_COUNT, result.getErrorType());

        result.setErrorType(ErrorType.MOVE_COUNT_MISMATCH);
        assertEquals(ErrorType.MOVE_COUNT_MISMATCH, result.getErrorType());

        result.setErrorType(ErrorType.INVALID_MOVE);
        assertEquals(ErrorType.INVALID_MOVE, result.getErrorType());

        result.setErrorType(ErrorType.INCOMPLETE_SOLUTION);
        assertEquals(ErrorType.INCOMPLETE_SOLUTION, result.getErrorType());

        result.setErrorType(ErrorType.VALIDATION_ERROR);
        assertEquals(ErrorType.VALIDATION_ERROR, result.getErrorType());
    }

    @Test
    void setValidWithMessage_Success() {
        ValidationResult result = new ValidationResult();
        result.setValid(true);
        result.setMessage("Valid solution");
        result.setErrorType(null);

        assertTrue(result.isValid());
        assertEquals("Valid solution", result.getMessage());
        assertNull(result.getErrorType());
    }

    @Test
    void setInvalidWithError_Success() {
        ValidationResult result = new ValidationResult();
        result.setValid(false);
        result.setMessage("Invalid move detected");
        result.setErrorType(ErrorType.INVALID_MOVE);

        assertFalse(result.isValid());
        assertEquals("Invalid move detected", result.getMessage());
        assertEquals(ErrorType.INVALID_MOVE, result.getErrorType());
    }
}