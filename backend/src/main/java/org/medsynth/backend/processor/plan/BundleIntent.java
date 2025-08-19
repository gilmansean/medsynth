package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Coding;

import java.time.Instant;
import java.util.List;

/**
 * Represents the intent or purpose of a FHIR Bundle resource.
 * Encapsulates metadata and properties necessary to describe the bundle's
 * type, behavior, and context within the system.
 * <p>
 * The intent is evaluated and used to guide processing, validation, and
 * application of the resources contained within the bundle.
 * <p>
 * Key Characteristics:
 * - `type`: Specifies the type of the bundle (e.g., TRANSACTION, BATCH, MESSAGE, DOCUMENT, etc.).
 * - `atomic`: Indicates whether the processing should be atomic (e.g., for a TRANSACTION bundle).
 * - `identifier`: A unique identifier for the bundle, used for idempotency. Null if not provided.
 * - `assembledAt`: The timestamp when the bundle was assembled. Null if absent.
 * - `messageEvent`: Specifies the event defined in the MessageHeader for MESSAGE bundles. Null for other types.
 * - `profiles`: Contains the list of profiles associated with the bundle's meta section. May be empty.
 * - `hasSignature`: A flag indicating whether the bundle contains a signature.
 */
public record BundleIntent(
        BundleType type,
        boolean atomic,
        String identifier,
        Instant assembledAt,
        Coding messageEvent,
        List<String> profiles,
        boolean hasSignature
) {
}
