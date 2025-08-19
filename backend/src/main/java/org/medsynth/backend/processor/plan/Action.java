package org.medsynth.backend.processor.plan;

/**
 * Defines the types of actions that can be performed within the system.
 * Each action represents a specific operation or intent and is used
 * as part of the {@link EntryIntent} model for handling healthcare workflows.
 * <p>
 * Enum Values:
 * - SAVE: Represents the creation or upsert of resources.
 * - UPDATE: Represents the modification of existing resources.
 * - DELETE: Represents the removal of resources.
 * - RETRIEVE: Represents the querying or fetching of resources.
 * - UNKNOWN: Represents an unrecognized or unspecified action.
 * <p>
 * Future extensions, such as MERGE, LINK, UNLINK, ACK, etc., may be added
 * to support additional functionality, with corresponding mappings required
 * in:
 * - org.medsynth.backend.processor.routing.DefaultIntentResolver.HL7_TRIGGER_TO_ACTION
 * - org.medsynth.backend.processor.routing.DefaultIntentResolver.FHIR_EVENT_CODE_TO_ACTION
 */
public enum Action {
    SAVE,
    UPDATE,
    DELETE,
    RETRIEVE,
    UNKNOWN
}