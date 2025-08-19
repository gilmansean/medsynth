package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Resource;

/**
 * Represents the intent of processing an individual FHIR Resource entry in a bundle.
 * Captures metadata and context necessary for interpreting and processing a resource
 * within the workflow defined by surrounding operations.
 * <p>
 * This class operates as an immutable record containing key information about an entry's
 * action, resource type, event context, and position within a bundle.
 * <p>
 * Key Characteristics:
 * - `action`: Specifies the intended operation on the resource (e.g., SAVE, UPDATE, DELETE, etc.).
 * - `resourceType`: Indicates the FHIR Resource class type (e.g., Patient.class, Observation.class).
 * - `eventCode`: Represents the event that triggered the action (e.g., HTTP verbs or custom codes).
 * - `resourceHint`: Provides a textual hint about the resource type (e.g., "Patient", "Observation").
 * - `resource`: Holds the actual FHIR resource instance to which the intent applies.
 * - `request`: Includes a snapshot of the entry's request metadata; null for MESSAGE bundles.
 * - `fullUrl`: Captures the `entry.fullUrl`, which is used as a reference or identifier; may be null.
 * - `index`: Reflects the entry's original position in the bundle for processing or ordering purposes.
 * <p>
 * Functional Behavior:
 * - Includes a utility method (`isNotExecutable`) to determine whether the intent lacks the
 * necessary information (e.g., action, resource, or resource type) to be executed.
 * <p>
 * Utilization:
 * This record is particularly useful for processing FHIR Bundles where each entry needs to
 * be interpreted and handled independently while retaining traceability and contextual alignment.
 * <p>
 * Immutability:
 * The record provides immutability guarantees, ensuring the captured context remains consistent
 * throughout the lifecycle of processing.
 * <p>
 * Relationship:
 * Designed to work in conjunction with other components, such as {@code BundleIntent}, for
 * managing higher-level workflows and deriving actionable insights from bundle-level or entry-level
 * contexts.
 */
public record EntryIntent<T extends Resource>(
        Action action,
        Class<T> resourceType,
        String eventCode,
        String resourceHint,
        T resource,
        EntryRequestSnapshot request,
        String fullUrl,
        int index
) {
    /**
     * Determines whether the current entry lacks sufficient information to be executed.
     * The method evaluates if the intended action is set to `Action.UNKNOWN`,
     * or if the resource or resource type is null.
     *
     * @return true if the entry is not executable due to an undefined action,
     * a null resource, or a null resource type; otherwise, false.
     */
    public boolean isNotExecutable() {
        return action == Action.UNKNOWN || resource == null || resourceType == null;
    }

}