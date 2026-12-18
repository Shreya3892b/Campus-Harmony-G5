package com.campusharmony.exception;

/**
 * Unchecked exception thrown when a requested record is not found.
 */
public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
