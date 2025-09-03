package org.medsynth.backend.exception;

/**
 * The base exception for all exceptions within the MedSynth application.
 * This class serves as a parent for application-specific exceptions,
 * making it easier to distinguish between internal and external exceptions.
 * <p>
 * Extend this exception to create specific exceptions for your application.
 * </p>
 */
public class MedSynthException extends Exception {

    /**
     * Constructs a new {@code MedSynthException} with {@code null} as its detail message.
     * The cause is not initialized and must be initialized later if needed.
     */
    public MedSynthException() {
        super();
    }

    /**
     * Constructs a new {@code MedSynthException} with the specified detail message.
     *
     * @param message The detail message, saved for later retrieval by {@link #getMessage()}.
     */
    public MedSynthException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code MedSynthException} with the specified detail message
     * and cause.
     *
     * @param message The detail message, saved for later retrieval by {@link #getMessage()}.
     * @param cause   The cause, saved for later retrieval by {@link #getCause()}.
     *                May be {@code null} to indicate the cause is nonexistent or unknown.
     */
    public MedSynthException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code MedSynthException} with the specified cause and a detail
     * message of {@code (cause == null ? null : cause.toString())}, which typically contains
     * the class and detail message of {@code cause}.
     *
     * @param cause The cause, saved for later retrieval by {@link #getCause()}.
     *              May be {@code null} to indicate the cause is nonexistent or unknown.
     */
    public MedSynthException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructs a new {@code MedSynthException} with the specified detail message,
     * cause, suppression enabled or disabled, and writable stack trace enabled or disabled.
     *
     * @param message            The detail message.
     * @param cause              The cause. (A {@code null} value is permitted, and indicates
     *                           that the cause is nonexistent or unknown.)
     * @param enableSuppression  Whether or not suppression is enabled or disabled.
     * @param writableStackTrace Whether or not the stack trace should be writable.
     */
    protected MedSynthException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}