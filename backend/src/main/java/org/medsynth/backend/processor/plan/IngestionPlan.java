package org.medsynth.backend.processor.plan;

import java.util.List;

/**
 * Represents a plan for processing a FHIR Bundle and its contained entries within the system.
 * The primary purpose of this record is to encapsulate the intent and context for ingesting
 * and handling a bundle, alongside its individual entry intents.
 * <p>
 * Key Characteristics:
 * - `bundle`: Defines the overarching intent of the FHIR Bundle, including type,
 * processing context, and associated metadata.
 * - `entries`: A list of {@code EntryIntent} objects, each representing the intent
 * and processing context for an individual resource within the bundle.
 * <p>
 * Functional Behavior:
 * - This record serves as a high-level abstraction for managing the ingestion of
 * FHIR Bundles by combining the bundle-level metadata with specific intents
 * for its entries.
 * - It forms the basis for processing workflows where both summary-level (bundle-wide)
 * and granular (entry-level) processing actions need to be taken in a coordinated manner.
 * <p>
 * Immutability:
 * - Ensures the integrity of the ingestion plan by enforcing an immutable structure.
 * Once a plan is created, it cannot be modified, thus promoting consistency and
 * predictability in processing.
 * <p>
 * Relationship:
 * - Works in conjunction with {@code BundleIntent} for guiding bundle-level operations.
 * - Integrates with {@code EntryIntent} to represent and process individual resources
 * as part of a cohesive ingestion workflow.
 */
public record IngestionPlan(
        BundleIntent bundle,
        List<EntryIntent<?>> entries
) {
}
