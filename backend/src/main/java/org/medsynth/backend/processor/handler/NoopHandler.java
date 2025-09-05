package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.Resource;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A no-operation implementation of the {@link FhirHandler} interface for handling FHIR resources.
 * This handler does not perform any meaningful operations on the provided intents and is designed
 * to act as a placeholder or fallback handler. It can optionally log warnings for unhandled resources.
 * <p>
 * This class processes all FHIR resource types as indicated by the catch-all payload type definition.
 */
public final class NoopHandler implements FhirHandler<Resource> {
    private static final Logger log = LoggerFactory.getLogger(NoopHandler.class);
    private final boolean warn;

    public NoopHandler(boolean warn) {
        this.warn = warn;
    }

    /**
     * Processes the given {@code EntryIntent} by logging a warning for unhandled resource types
     * and returning a no-operation {@code TransactionEntry} with an applied status.
     *
     * @param intent The {@code EntryIntent} object representing the intended action to be
     *               performed on a specific FHIR resource. It includes the resource type,
     *               action, index, full URL, and additional contextual details.
     * @return A {@code TransactionEntry} indicating a no-operation with an applied status.
     * @throws FhirHandlerException If an error occurs during the processing of the intent.
     */
    @Override
    public TransactionEntry<Resource> apply(EntryIntent<Resource> intent) throws FhirHandlerException {
        if (warn) {
            log.warn("Dropping unhandled resource type={} index={} fullUrl={} action={}",
                    intent.resourceHint(), intent.index(), intent.fullUrl(), intent.action());
        }
        // swallow
        return new TransactionEntry<>(Operation.NOOP, Resource.class, null, null, null, null, StepStatus.APPLIED);
    }

    /**
     * Handles the rollback operation for a transaction step in a no-operation (noop) scenario.
     * As no changes are made during a noop operation, this implementation does not perform
     * any actions during the rollback.
     *
     * @param step The {@code TransactionEntry} instance that represents the operation
     *             to be rolled back. Contains information about the transaction type,
     *             the resource state before and after the operation, and other details.
     * @throws FhirHandlerException If an unexpected error occurs during the rollback process.
     */
    @Override
    public void rollback(TransactionEntry<Resource> step) throws FhirHandlerException {
        //Do nothing for noop, nothing was done in the first place.
        if (warn) {
            log.warn("Dropping unhandled rollback for resource type={} index={} fullUrl={} action={}",
                    step.beforeSnapshot().getResourceType(), step.beforeSnapshot().getIdElement().getIdPart(),
                    step.beforeSnapshot().getIdElement().getBaseUrl(), step.operation());
        }
    }

    @Override
    public Class<Resource> payloadType() {
        return Resource.class;
    }
}