package org.medsynth.backend.processor.handler;

/**
 * Enum representing the policy for handling unknown or unrecognized resource types
 * in the processing pipelines. This policy determines the behavior of the system
 * when encountering a resource type that does not have a corresponding handler.
 * <p>
 * The available policies are:
 * - FAIL: Throw an exception upon encountering an unknown resource type.
 * - DROP: Silently ignore any unhandled resource type.
 * - WARN_DROP: Log a warning before ignoring an unhandled resource type.
 */
public enum MissingHandlerPolicy {
    FAIL,
    DROP,
    WARN_DROP
}
