package org.medsynth.backend.processor.handler;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Observation;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.medsynth.backend.service.ObservationService;
import org.springframework.stereotype.Service;

import static org.medsynth.backend.processor.plan.Operation.*;

/**
 * Handles FHIR Observation processing including create, update, delete, and retrieve operations.
 * Implements the {@link FhirHandler} interface for processing Observation resources.
 * <p>
 * Responsibilities include:
 * - Converting FHIR Observation resources to the internal domain model and vice versa
 * - Coordinating CRUD operations for Observation entities via the {@link ObservationService}
 * - Managing the lifecycle of transaction entries for applied operations
 * - Supporting rollback of operations based on their transaction entry state
 * <p>
 * This class provides the core handling logic for Observation resources in the FHIR processing pipeline.
 */
@Service
@Slf4j
public class FhirObservationHandler implements FhirHandler<Observation> {
    private final ObservationService observationService;

    public FhirObservationHandler(ObservationService observationService) {
        this.observationService = observationService;
    }

    /**
     * Processes an {@link EntryIntent} for FHIR {@link Observation} resources by performing the
     * appropriate action (CREATE, UPDATE, DELETE, or RETRIEVE) on the domain Observation entity.
     * Converts the Observation resource to the internal domain representation, applies the action,
     * and maps the result back to the FHIR resource. Returns a {@link TransactionEntry} capturing
     * the operation details and status.
     *
     * @param intent the action and context for processing the Observation resource, containing
     *               the requested operation type and associated resource data.
     * @return a {@link TransactionEntry} summarizing the operation performed on the Observation resource,
     * including the operation type, initial state, resulting state, and the overall transaction status.
     * @throws FhirHandlerException if any error occurs during processing, such as database access issues
     *                   or invalid data in the provided resource.
     */
    @Override
    @Timed("medsynth.backend.processor.handler.FhirObservationHandler.apply")
    @Counted("medsynth.backend.processor.handler.FhirObservationHandler.apply")
    public TransactionEntry<Observation> apply(EntryIntent<Observation> intent) throws FhirHandlerException {
        org.medsynth.backend.domain.Observation observation = org.medsynth.backend.domain.Observation.fromFhir(intent.resource());
        org.medsynth.backend.domain.Observation origionalObservation = null;
        org.medsynth.backend.domain.Observation alteredObservation = null;
        Operation operation;
        try {
            switch (intent.action()) {
                case SAVE:
                    operation = Operation.CREATE;
                    observationService.saveObservation(observation);
                    alteredObservation = observationService.findObservationById(observation.getId());
                    break;

                case UPDATE:
                    operation = UPDATE;
                    origionalObservation = observationService.findObservationById(observation.getId());
                    observationService.updateObservation(observation);
                    alteredObservation = observationService.findObservationById(observation.getId());
                    break;

                case DELETE:
                    operation = DELETE;
                    origionalObservation = observationService.findObservationById(observation.getId());
                    observationService.deleteObservation(observation.getId());
                    break;

                case RETRIEVE:
                    operation = NOOP;
                    origionalObservation = observationService.findObservationById(observation.getId());
                    alteredObservation = origionalObservation;

                default:
                    // skip unrecognized action types
                    operation = NOOP;
                    log.info("Unhandled Action Type {} for observation id {}", intent.action(), observation.getId());
                    break;
            }
        } catch (MedSynthException e) {
            throw new FhirHandlerException(e);
        }
        return new TransactionEntry<Observation>(operation,
                Observation.class,
                null,
                null,
                org.medsynth.backend.domain.Observation.toFhirObservation(origionalObservation),
                org.medsynth.backend.domain.Observation.toFhirObservation(alteredObservation),
                StepStatus.APPLIED);
    }

    /**
     * Reverts the operation represented by the given transaction step.
     * This method handles rollback actions for CREATE, UPDATE, DELETE,
     * and NOOP operations on an observation entity.
     *
     * @param step the transaction step containing information about
     *             the operation to be reverted, including the before
     *             and after snapshots of the Observation entity.
     * @throws FhirHandlerException if an exception occurs during the rollback operation.
     */
    @Override
    @Timed("medsynth.backend.processor.handler.FhirObservationHandler.rollback")
    @Counted("medsynth.backend.processor.handler.FhirObservationHandler.rollback")
    public void rollback(TransactionEntry<Observation> step) throws FhirHandlerException {

        try {
            switch (step.operation()) {
                case CREATE -> {
                    if (step.afterSnapshot().getId() != null) {
                        observationService.deleteObservation(step.afterSnapshot().getId());
                    }
                }
                case UPDATE -> {
                    if (step.beforeSnapshot() != null && step.beforeSnapshot().getId() != null) {
                        observationService.updateObservation(org.medsynth.backend.domain.Observation.fromFhir(step.beforeSnapshot()));
                    }
                }
                case DELETE -> {
                    if (step.beforeSnapshot() != null && step.beforeSnapshot().getId() != null) {
                        observationService.saveObservation(org.medsynth.backend.domain.Observation.fromFhir(step.beforeSnapshot()));
                    }
                }
                case NOOP -> {
                    // Nothing to revert.  Happy times!
                }
            }
        } catch (MedSynthException e) {
            throw new FhirHandlerException(e);
        }
    }

    @Override
    public Class<Observation> payloadType() {
        return Observation.class;
    }
}

