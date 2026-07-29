package org.medsynth.backend.exception;

/**
 * Indicates that an API request is syntactically valid but violates a request rule.
 */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
