package org.medsynth.backend.exception;

/**
 * General exception for errors occurring while handling FHIR resources.
 * This exception should be used for any FHIR-specific operations, such as
 * parsing, processing, or validating FHIR bundles.
 */
public class FhirHandlerException extends FhirProcessingException {

    /**
     * Constructs a new {@code FhirHandlerException} with {@code null} as its detail message.
     */
    public FhirHandlerException() {
        super();
    }

    /**
     * Constructs a new {@code FhirHandlerException} with the specified detail message.
     *
     * @param message The detail message, saved for later retrieval by {@link #getMessage()}.
     */
    public FhirHandlerException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code FhirHandlerException} with the specified detail message and cause.
     *
     * @param message The detail message.
     * @param cause   The cause, saved for later retrieval by {@link #getCause()}.
     */
    public FhirHandlerException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code FhirHandlerException} with the specified cause.
     * The detail message is set to {@code cause == null ? null : cause.toString()}.
     *
     * @param cause The cause of the exception.
     */
    public FhirHandlerException(Throwable cause) {
        super(cause);
    }
}