package org.medsynth.backend.processor.plan;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.MessageHeader;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * BundlePlanner is responsible for transforming a FHIR Bundle into an IngestionPlan.
 * It extracts the intent of the bundle and constructs intents for its entries, enabling
 * subsequent processing, validation, and application of the resources contained within the bundle.
 * <p>
 * Responsibilities:
 * - Plan and create ingestion strategies for FHIR bundles based on their type and content.
 * - Evaluate and resolve the bundle’s intent, including metadata such as type, identifier,
 * assembly timestamp, and associated profiles.
 * - Generate entry-specific intents based on the bundle type (e.g., TRANSACTION, BATCH, MESSAGE).
 * - Handle specific behaviors for MESSAGE bundles, including parsing associated MessageHeader events.
 * <p>
 * Methods:
 * <p>
 * plan:
 * - Constructs an ingestion plan for the provided FHIR bundle.
 * - Extracts the bundle’s intent and generates a list of entry intents specific to the bundle's type.
 * - Returns an IngestionPlan containing the resolved BundleIntent and a list of EntryIntents.
 * <p>
 * resolveBundleIntent:
 * - Derives the intent of a given FHIR bundle by extracting metadata such as type, atomicity,
 * identifier, timestamps, message event (if applicable), profiles, and signature information.
 * - Handles MESSAGE-specific processing to extract event details from the MessageHeader resource.
 * - Returns a resolved BundleIntent encapsulating the bundle's metadata and purpose.
 */
@Service
@Slf4j
public class BundlePlanner {

    /**
     * Constructs an ingestion plan for the specified FHIR Bundle.
     * The method analyzes the bundle to derive its intent and generates
     * entry-specific intents based on the bundle's type. This allows
     * for the processing, validation, and application of its resources.
     *
     * @param bundle the FHIR Bundle resource to be processed. The bundle may
     *               contain various types of entries, such as TRANSACTION,
     *               BATCH, MESSAGE, or others, each requiring specific handling.
     * @return an IngestionPlan object containing the resolved BundleIntent and
     * a list of EntryIntent objects representing the intents for the
     * individual entries in the bundle.
     */
    @Timed("medsynth.backend.processor.plan.BundlePlanner.plan.timed")
    @Counted("medsynth.backend.processor.plan.BundlePlanner.plan.counted")
    public IngestionPlan plan(Bundle bundle) {
        log.debug("Planning ingestion plan for bundle {}", bundle.getIdElement().getIdPart());
        BundleIntent bundleIntent = resolveBundleIntent(bundle);
        List<EntryIntent<?>> entryIntents = switch (bundle.getType()) {
            case TRANSACTION, BATCH -> EntryIntentBuilder.fromTransactionOrBatch(bundle);
            case MESSAGE -> EntryIntentBuilder.fromMessage(bundle);
            default -> EntryIntentBuilder.heuristicUpserts(bundle);
        };
        return new IngestionPlan(bundleIntent, entryIntents);
    }

    /*
     * Resolves the intent of a given FHIR Bundle by extracting various metadata,
     * such as its type, atomicity, identifier, assembly timestamp, event details (if MESSAGE type),
     * associated profiles, and signature information. This information is encapsulated
     * into a BundleIntent object for further processing.
     *
     */
    private BundleIntent resolveBundleIntent(Bundle bundle) {
        Bundle.BundleType type = bundle.getType();
        boolean atomic = type == Bundle.BundleType.TRANSACTION;
        String identifier = bundle.hasIdentifier() ? bundle.getIdentifier().getValue() : null;
        Instant assembledAt = bundle.hasTimestamp() ? bundle.getTimestamp().toInstant() : null;

        // Message event (if MESSAGE)
        Coding event = null;
        if (type == Bundle.BundleType.MESSAGE) {
            log.debug("Extracting event details from MessageHeader resource");
            MessageHeader messageHeader = bundle.getEntry().stream()
                    .map(Bundle.BundleEntryComponent::getResource)
                    .filter(resource -> resource instanceof MessageHeader)
                    .map(resource -> (MessageHeader) resource)
                    .findFirst().orElse(null);
            if (messageHeader != null && messageHeader.hasEvent()) {
                Type eventType = messageHeader.getEvent();
                if (eventType instanceof Coding coding) {
                    event = coding;
                } else if (eventType instanceof UriType uri) {
                    // If it's a URI, you may want to wrap it in a Coding for consistency
                    event = new Coding().setSystem("urn:uri").setCode(uri.getValue());
                }
            }
        }

        List<String> profiles = (bundle.hasMeta() && bundle.getMeta().hasProfile())
                ? bundle.getMeta().getProfile().stream().map(PrimitiveType::getValue).toList()
                : List.of();

        boolean hasSignature = bundle.hasSignature();

        log.debug("Bundle intent resolved: type={}, atomic={}, identifier={}, assembledAt={}, event={}", type, atomic, identifier, assembledAt, event);
        return new BundleIntent(type, atomic, identifier, assembledAt, event, profiles, hasSignature);
    }

}
