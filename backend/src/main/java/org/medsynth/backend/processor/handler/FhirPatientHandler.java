package org.medsynth.backend.processor.handler;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Patient;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.medsynth.backend.service.PatientService;
import org.springframework.stereotype.Service;

import static org.medsynth.backend.processor.plan.Operation.*;

/**
 * The FhirPatientHandler class implements the FhirHandler interface
 * for handling FHIR Patient resources. This class serves as a mediator
 * between FHIR Patient resources and internal domain-specific Patient
 * objects and includes logic to process and rollback FHIR operations.
 * <p>
 * Responsibilities:
 * - Translates FHIR Patient resources to internal domain objects and vice versa.
 * - Handles various FHIR resource actions such as CREATE, UPDATE, DELETE, and RETRIEVE.
 * - Logs unhandled or unsupported actions.
 * - Allows rollback of operations performed on Patient data during transaction processing.
 * <p>
 * Main Methods:
 * - payloadType(): Returns the type of the FHIR resource this handler manages.
 * - apply(): Processes an EntryIntent for a FHIR Patient resource and performs
 * corresponding actions in the internal domain.
 * - rollback(): Reverts the changes made by the apply() method based on
 * the TransactionEntry object.
 * <p>
 * Dependencies:
 * - PatientService: Used to interact with internal patient data storage
 * and handle business logic related to Patient data.
 * <p>
 * Workflow:
 * 1. Convert the FHIR Patient resource in the EntryIntent object to a
 * domain-specific Patient object.
 * 2. Based on the action (SAVE, UPDATE, DELETE, RETRIEVE), perform the
 * corresponding operation on the Patient data.
 * 3. Return a TransactionEntry containing the operation details and
 * before-and-after snapshots of the Patient data.
 * 4. If necessary, rollback changes using the rollback() method.
 */
@Service
@Slf4j
public class FhirPatientHandler implements FhirHandler<Patient> {
    private final PatientService patientService;

    public FhirPatientHandler(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Applies the given `EntryIntent <org.hl7.fhir.r4.model.Patient>` and processes it based on the specified action.
     * The method handles operations such as creating, updating, deleting, or retrieving a Patient.
     *
     * @param intent the intent encapsulating the action type and the patient data to be processed
     * @return a `TransactionEntry<org.hl7.fhir.r4.model.Patient>` object containing details about the transaction, including
     * the operation performed, patient data before and after the operation, and the transaction status
     * @throws FhirHandlerException if an error occurs during the operation
     */
    @Override
    @Timed("medsynth.backend.processor.handler.FhirPatientHandler.apply")
    @Counted("medsynth.backend.processor.handler.FhirPatientHandler.apply")
    public TransactionEntry<Patient> apply(EntryIntent<Patient> intent) throws FhirHandlerException {
        if (intent == null) {
            throw new IllegalArgumentException("EntryIntent cannot be null");
        }
        org.medsynth.backend.domain.Patient patient = org.medsynth.backend.domain.Patient.fromFhir(intent.resource());
        org.medsynth.backend.domain.Patient origionalPatient = null;
        org.medsynth.backend.domain.Patient alteredPatient = null;
        Operation operation;
        log.info("Processing Patient {} Operation {}", patient.getId(), intent.action());
        try {
            switch (intent.action()) {
                case SAVE:  // For creating a new Patient (e.g., ADT^A01)
                    operation = Operation.CREATE;
                    patientService.savePatient(patient);
                    alteredPatient = patientService.getPatient(patient.getId());
                    break;

                case UPDATE:  // For updating an existing Patient (e.g., ADT^A08)
                    operation = UPDATE;
                    origionalPatient = patientService.getPatient(patient.getId());
                    patientService.updatePatient(patient);
                    alteredPatient = patientService.getPatient(patient.getId());
                    break;

                case DELETE:  // Hypothetical delete action type
                    operation = DELETE;
                    origionalPatient = patientService.getPatient(patient.getId());
                    patientService.deletePatient(patient.getId());
                    break;

                case RETRIEVE:
                    operation = NOOP;
                    origionalPatient = patientService.getPatient(patient.getId());
                    alteredPatient = origionalPatient;

                default:
                    // skip unrecognized action types
                    operation = NOOP;
                    log.info("Unhandled Action Type {} for patient id {}", intent.action(), patient.getId());
                    break;
            }
        } catch (MedSynthException e) {
            throw new FhirHandlerException(e);
        }
        return new TransactionEntry<Patient>(operation,
                Patient.class,
                null,
                null,
                org.medsynth.backend.domain.Patient.toFhirPatient(origionalPatient),
                org.medsynth.backend.domain.Patient.toFhirPatient(alteredPatient),
                StepStatus.APPLIED);
    }

    /**
     * Reverts changes made to a patient record based on the operation type of the given transaction entry.
     * This method performs rollback operations for CREATE, UPDATE, DELETE, or NOOP operations.
     *
     * @param step The transaction entry containing information about the operation,
     *             as well as the before and after snapshots of the patient record.
     * @throws FhirHandlerException If an error occurs while performing the rollback operation.
     */
    @Override
    @Timed("medsynth.backend.processor.handler.FhirPatientHandler.rollback")
    @Counted("medsynth.backend.processor.handler.FhirPatientHandler.rollback")
    public void rollback(TransactionEntry<Patient> step) throws FhirHandlerException {
        if (step == null) {
            throw new IllegalArgumentException("TransactionEntry cannot be null");
        }
        if (step.operation() == null) {
            throw new IllegalArgumentException("TransactionEntry operation cannot be null");
        }
        log.info("Performing Rollback for Patient {} Operation {}", step.beforeSnapshot() == null ? null : step.beforeSnapshot().getId(), step.operation());
        try {
            switch (step.operation()) {
                case CREATE -> {
                    if (step.afterSnapshot().getId() != null) {
                        patientService.deletePatient(step.afterSnapshot().getId());
                    }
                }
                case UPDATE -> {
                    if (step.beforeSnapshot() != null && step.beforeSnapshot().getId() != null) {
                        patientService.updatePatient(org.medsynth.backend.domain.Patient.fromFhir(step.beforeSnapshot()));
                    }
                }
                case DELETE -> {
                    if (step.beforeSnapshot() != null && step.beforeSnapshot().getId() != null) {
                        patientService.savePatient(org.medsynth.backend.domain.Patient.fromFhir(step.beforeSnapshot()));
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
    public Class<Patient> payloadType() {
        return Patient.class;
    }
}
