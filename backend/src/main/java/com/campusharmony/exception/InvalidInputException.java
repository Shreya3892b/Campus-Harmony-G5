package com.campusharmony.exception;

/**
 * Checked custom exception thrown when user input or CSV data fails validation.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
