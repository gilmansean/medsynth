package org.medsynth.backend.processor.plan;

/**
 * Represents the status of a processing step within the system.
 * This enumeration is used to indicate the outcome of applying or rolling back
 * a particular step in a process or workflow.
 * <p>
 * Enum Values:
 * - APPLIED: Indicates that the step has been successfully executed and applied.
 * - ROLLED_BACK: Indicates that the step has been reverted or undone as part of a rollback.
 * - FAILED: Indicates that the step execution has failed.
 * <p>
 * Usage of this enumeration allows precise tracking of step outcomes, enabling
 * better error handling, debugging, and consistent workflow processing.
 */
public enum StepStatus {
    APPLIED,
    ROLLED_BACK,
    FAILED
}
