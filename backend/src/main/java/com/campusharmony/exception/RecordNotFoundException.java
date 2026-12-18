package com.campusharmony.exception;

/**
 * Unchecked custom exception thrown when a requested record is missing.
 */
public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
