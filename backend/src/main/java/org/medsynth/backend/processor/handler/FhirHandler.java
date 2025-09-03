package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.Resource;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.processor.plan.Action;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.TransactionEntry;

/**
 * Represents the contract for handling FHIR resources and performing operations
 * based on defined intents. This interface supports generic handling of different
 * FHIR resource types and ensures idempotent rollback of operations when needed.
 *
 * @param <T> The specific FHIR resource type that this handler processes.
 *            Must extend the Resource class.
 */
public interface FhirHandler<T extends Resource> {
    /**
     * Applies the given intent to perform an operation on the associated FHIR resource.
     * This method processes the specified intent, executes the corresponding action,
     * and returns a {@code TransactionEntry} that outlines the details of the operation
     * performed, including how to undo it if necessary.
     *
     * @param intent The {@code EntryIntent} object that encapsulates the intended
     *               action to be performed on a specific FHIR resource. It contains
     *               the resource, operation type, and additional contextual details.
     * @return A {@code TransactionEntry} that provides information about the
     * operation performed, its outcome, and how to reverse it if needed.
     * @throws FhirHandlerException If an error occurs while processing the intent.
     */
    TransactionEntry<T> apply(EntryIntent<T> intent) throws FhirHandlerException;

    /**
     * Reverts the effects of the specified transaction step, ensuring that the operation
     * is undone in an idempotent manner. This method is expected to handle rollback
     * actions appropriately based on the operation type (CREATE, UPDATE, DELETE, or NOOP)
     * and the provided snapshots.
     *
     * @param step The {@code TransactionEntry} instance representing the operation to
     *             be rolled back. It contains details about the operation type, resource
     *             state before and after the operation, and other contextual information.
     * @throws FhirProcessingException If an error occurs during the rollback process.
     */
    void rollback(TransactionEntry<T> step) throws FhirProcessingException;

    /**
     * Determines whether the given class type is supported by this handler.
     * A class type is considered supported if it matches or is assignable from
     * the payload type handled by this implementation.
     *
     * @param clazz the {@code Class} object representing the type to be checked for support
     * @return {@code true} if the specified class type is supported, {@code false} otherwise
     */
    default boolean supports(Class<?> clazz) {
        return payloadType().isAssignableFrom(clazz);
    }

    /**
     * Retrieves the type of the payload that this handler processes.
     * This type defines the specific FHIR resource class this handler is designed to handle.
     *
     * @return The {@code Class} object representing the type of the payload handled by the implementation.
     */
    Class<T> payloadType();

    /**
     * Determines whether the specified action is supported by the handler.
     * This method can be overridden by implementations if only specific actions
     * are supported.
     *
     * @param action the {@code Action} to check for support
     * @return {@code true} if the action is supported, {@code false} otherwise
     */
    default boolean supports(Action action) {
        return true;
    }
}
