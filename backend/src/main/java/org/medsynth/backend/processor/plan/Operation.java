package org.medsynth.backend.processor.plan;

/**
 * Represents the type of operation performed by a handler and provides the
 * ability to determine the necessary rollback or undo procedure based on the
 * executed operation.
 * <p>
 * The following operations can be represented:
 * - CREATE: Signifies the creation of a new entity or resource.
 * - UPDATE: Denotes modifications made to an existing entity or resource.
 * - DELETE: Represents the removal or deletion of a resource.
 * - NOOP: Indicates that no operation or change was performed.
 * <p>
 * This enumeration allows handlers to encapsulate the nature of their work,
 * enabling consistent interpretations and facilitating potential rollback
 * mechanisms if necessary.
 */
public enum Operation {
    CREATE,
    UPDATE,
    DELETE,
    NOOP
}
