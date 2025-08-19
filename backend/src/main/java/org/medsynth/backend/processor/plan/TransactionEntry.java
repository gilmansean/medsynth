package org.medsynth.backend.processor.plan;

/**
 * Represents an immutable entry within a transaction, capturing details about
 * an operation performed on a resource, its state before and after the operation,
 * and metadata needed to track the status of the processing step.
 * <p>
 * This record serves as a snapshot of a single transaction or step within a larger
 * process, providing a structured representation of the operation's impact and
 * status. It is particularly suited for scenarios where consistent tracking,
 * auditing, or rollback operations are required.
 * <p>
 * Key Characteristics:
 * - `operation`: Specifies the type of operation performed (e.g., CREATE, UPDATE, DELETE, NOOP).
 * - `resourceType`: Indicates the class type of the resource being processed.
 * - `businessId`: A unique identifier for the resource in the business context, typically
 * used for idempotency or lookup purposes.
 * - `persistedId`: The persistent identifier assigned to the resource after it has been
 * created or loaded from the database.
 * - `beforeSnapshot`: The state of the resource prior to the operation, applicable
 * primarily for UPDATE or DELETE operations.
 * - `afterSnapshot`: The state of the resource after the operation; useful for generating
 * events or persisting changes.
 * - `status`: Captures the outcome of the step, indicating whether the operation
 * has been applied, rolled back, or failed.
 * <p>
 * Functional Behavior:
 * - Encapsulates both the input and output states of a resource, allowing for detailed
 * tracking of changes and their results within a transaction.
 * - Facilitates rollback or undo processing by retaining information about the
 * pre-operation state (`beforeSnapshot`) and applying the appropriate logic.
 * <p>
 * Utilization:
 * This record is designed to be used in workflows where resource lifecycle management,
 * processing consistency, and error handling are critical. By combining operation metadata,
 * resource states, and status tracking, it provides a versatile framework for transactional
 * processing in complex systems.
 */
public record TransactionEntry<T>(
        Operation operation,
        Class<T> resourceType,
        String businessId,
        String persistedId,
        T beforeSnapshot,
        T afterSnapshot,
        StepStatus status
) {
}
