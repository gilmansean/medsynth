package org.medsynth.backend.processor;

import ca.uhn.fhir.context.FhirContext;
import io.github.linuxforhealth.hl7.HL7ToFHIRConverter;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Resource;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.processor.handler.FhirHandler;
import org.medsynth.backend.processor.handler.FhirHandlerRegistry;
import org.medsynth.backend.processor.plan.BundlePlanner;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.IngestionPlan;
import org.medsynth.backend.processor.plan.TransactionContext;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.springframework.stereotype.Service;

/**
 * The {@code MessageProcessor} class provides methods for processing HL7 messages and FHIR bundles.
 * It handles the conversion of HL7 messages to FHIR JSON representation and processes the resulting FHIR bundles,
 * taking into account transactional and non-transactional workflows.
 * <p>
 * This class uses {@link FhirHandlerRegistry} for handler dispatching of specific FHIR resource types and
 * {@link BundlePlanner} for preparing ingestion plans.
 * <p>
 * Responsibilities:
 * - Converts HL7 messages to FHIR JSON and then to FHIR {@link Bundle}.
 * - Processes FHIR bundles in atomic (transactional) or non-transactional modes.
 * - Ensures execution priority based on FHIR resource types.
 * - Provides rollback mechanisms in case of failures during transactional processing.
 * <p>
 * The transactional processing mode ensures that all operations within a bundle execute atomically, rolling back changes
 * in case of partial failures. The non-transactional mode processes each bundle entry independently but logs errors while continuing execution.
 * <p>
 * Dependencies:
 * - {@link FhirHandlerRegistry}: Registry to fetch handlers for managing FHIR resource processing.
 * - {@link BundlePlanner}: Utility for creating processing plans for FHIR bundles.
 */
@Service
@Slf4j
public class MessageProcessor {

    private final FhirHandlerRegistry fhirHandlerRegistry;
    private final BundlePlanner bundlePlanner;

    public MessageProcessor(FhirHandlerRegistry fhirHandlerRegistry, BundlePlanner bundlePlanner) {
        this.fhirHandlerRegistry = fhirHandlerRegistry;
        this.bundlePlanner = bundlePlanner;
    }

    /**
     * Processes an HL7 message by converting it to a FHIR Bundle and further processing the Bundle.
     *
     * @param hl7Message the HL7 message to be transformed into a FHIR Bundle and processed
     * @throws MedSynthException if an error occurs during HL7 to FHIR conversion or processing the FHIR Bundle
     */
    @Timed("medsynth.backend.processor.MessageProcessor.process.hl7message.timed")
    @Counted("medsynth.backend.processor.MessageProcessor.process.hl7message.count")
    public void process(String hl7Message) throws MedSynthException {
        HL7ToFHIRConverter converter = new HL7ToFHIRConverter();
        String fhirJson = converter.convert(hl7Message);
        FhirContext fhirContext = FhirContext.forR4();
        Bundle fhirBundle = fhirContext.newJsonParser().parseResource(Bundle.class, fhirJson);
        process(fhirBundle);
    }

    /**
     * Processes the given bundle by creating an ingestion plan and determining
     * whether to process it atomically or non-transactionally.
     *
     * @param bundle the bundle to be processed
     * @throws MedSynthException if an error occurs during bundle processing
     */
    @Timed("medsynth.backend.processor.MessageProcessor.process.bundle.timed")
    @Counted("medsynth.backend.processor.MessageProcessor.process.bundle.count")
    public void process(Bundle bundle) throws MedSynthException {
        IngestionPlan plan = bundlePlanner.plan(bundle);
        if (plan.bundle().atomic()) {
            processAtomicBundle(plan);
        } else {
            processNonTransactionalBundle(plan);
        }
    }

    /*
     * Processes an atomic bundle within an ingestion plan, ensuring the bundle's entries are executed
     * in order, dependencies are resolved, and transactional consistency is maintained.
     * If an error occurs, all applied steps are rolled back in reverse order.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void processAtomicBundle(IngestionPlan plan) throws FhirProcessingException {
        TransactionContext transactionContext = new TransactionContext(plan.bundle().identifier());

        try {
            // optional: sort to satisfy dependencies (Patient before Observation, etc.)
            plan.entries().sort((intent, entryIntent) -> priority(intent.resourceHint()) - priority(entryIntent.resourceHint()));

            for (EntryIntent<? extends Resource> intent : plan.entries()) {
                if (intent.isNotExecutable())
                    throw new IllegalArgumentException("Bad entry at index " + intent.index());
                // Dispatch
                FhirHandler<Resource> handler = (FhirHandler<Resource>) fhirHandlerRegistry.getHandler(intent.resourceType());
                TransactionEntry<?> step = handler.apply((EntryIntent<Resource>) intent);
                transactionContext.push(step);
                // If a resource was created with a temporary fullUrl, remember mapping
                if (intent.fullUrl() != null && step != null && step.persistedId() != null) {
                    transactionContext.rememberFullUrl(intent.fullUrl(), step.persistedId());
                }
            }
        } catch (Exception failure) {
            // rollback in reverse order, best-effort, idempotent
            for (TransactionEntry<?> step : transactionContext.appliedSteps()) {
                try {
                    FhirHandler<Resource> handler = (FhirHandler<Resource>) fhirHandlerRegistry.getHandler((Class<? extends Resource>) step.resourceType());
                    handler.rollback((TransactionEntry<Resource>) step);
                } catch (Exception rbEx) {
                    // log and continue rolling back the rest
                }
            }
            throw failure; // bubble up as bundle failure
        }
    }

    /*
     * Processes a non-transactional ingestion bundle by sorting its entries based on resource hint priority
     * and invoking the appropriate FHIR handler for each entry. If an entry is not executable or an exception
     * occurs during processing, it logs the error and continues with the remaining entries.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void processNonTransactionalBundle(IngestionPlan plan) throws FhirProcessingException {
        plan.entries().sort((intent, entryIntent) -> priority(intent.resourceHint()) - priority(entryIntent.resourceHint()));
        for (EntryIntent<? extends Resource> intent : plan.entries()) {
            if (intent.isNotExecutable()) {
                log.warn("Bad entry at index {}", intent.index());
                continue;
            }
            // Dispatch
            FhirHandler<Resource> handler = (FhirHandler<Resource>) fhirHandlerRegistry.getHandler(intent.resourceType());
            try {
                handler.apply((EntryIntent<Resource>) intent);
            } catch (Exception e) {
                log.info("Failed to process entry at index {} of type {} but continuing on with the rest of the bundle.", intent.index(), intent.resourceType(), e);
            }
        }
    }

    private int priority(String rt) {
        if (rt == null) return 99;
        return switch (rt) {
            case "Patient", "Organization", "Practitioner", "Location" -> 0;
            case "Encounter", "EpisodeOfCare" -> 1;
            default -> 2;
        };
    }
}
