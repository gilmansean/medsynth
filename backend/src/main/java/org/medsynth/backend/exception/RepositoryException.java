package org.medsynth.backend.exception;

/**
 * General exception for errors occurring in the repository or persistence layer.
 * This exception should be used for anything involving database access, updates,
 * or other repository operations.
 */
public class RepositoryException extends MedSynthException {

    /**
     * Constructs a new {@code RepositoryException} with {@code null} as its detail message.
     */
    public RepositoryException() {
        super();
    }

    /**
     * Constructs a new {@code RepositoryException} with the specified detail message.
     *
     * @param message The detail message, saved for later retrieval by {@link #getMessage()}.
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code RepositoryException} with the specified detail message and cause.
     *
     * @param message The detail message.
     * @param cause   The cause, saved for later retrieval by {@link #getCause()}.
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code RepositoryException} with the specified cause.
     * The detail message is set to {@code cause == null ? null : cause.toString()}.
     *
     * @param cause The cause of the exception.
     */
    public RepositoryException(Throwable cause) {
        super(cause);
    }
}