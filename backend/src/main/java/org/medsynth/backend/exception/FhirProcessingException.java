package org.medsynth.backend.exception;

/**
 * Exception thrown when there is an issue processing a FHIR bundle.
 */
public class FhirProcessingException extends MedSynthException {

    /**
     * Constructs a new {@code FhirProcessingException} with {@code null} as its detail message.
     */
    public FhirProcessingException() {
        super();
    }

    /**
     * Constructs a new {@code FhirProcessingException} with the specified message.
     *
     * @param message The detail message explaining the reason for the exception.
     */
    public FhirProcessingException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code FhirProcessingException} with the specified cause.
     * The detail message is set to {@code cause == null ? null : cause.toString()}.
     *
     * @param cause The cause of the exception.
     */
    public FhirProcessingException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructs a new {@code FhirProcessingException} with the specified message and cause.
     *
     * @param message The detail message.
     * @param cause   The cause, saved for later retrieval.
     */
    public FhirProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

}