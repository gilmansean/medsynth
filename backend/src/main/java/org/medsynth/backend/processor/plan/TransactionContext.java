package org.medsynth.backend.processor.plan;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a transaction-scoped context shared across all handlers for a single bundle.
 * This class encapsulates the state and metadata associated with a specific transaction,
 * providing utilities for resource resolution, state tracking, and custom data sharing.
 * <p>
 * Responsibilities:
 * - Maintains a mapping between `fullUrl` and persisted identifiers to resolve references.
 * - Tracks the sequence of applied changes for potential rollback operations.
 * - Facilitates the handling of shared, transaction-specific state via a generic key-value store.
 * <p>
 * Key Features:
 * - `bundleId`: Unique identifier for the bundle associated with this transaction.
 * - `rememberFullUrl`: Stores a mapping between a reference's `fullUrl` and its persisted database identifier.
 * - `resolveFullUrl`: Retrieves the persisted identifier for a given `fullUrl` reference.
 * - `push`: Adds a transactional step (represented by `TransactionEntry`) to the rollback stack.
 * - `appliedSteps`: Provides access to all the transactional steps applied in LIFO order.
 * - `get`/`put`: Allows storing and retrieving arbitrary state information relevant to the transaction lifecycle.
 * <p>
 * Typical Usage:
 * Designed to manage the shared state within the context of FHIR transaction bundles, ensuring
 * that references and changes can be tracked, rolled back, or resolved efficiently for consistent processing.
 * <p>
 * Thread Safety:
 * This class is designed to be used per transaction and is not thread-safe for concurrent access.
 */
public class TransactionContext {
    private final String bundleId;
    private final Map<String, String> fullUrlToPersistedId = new HashMap<>();
    private final Deque<TransactionEntry<?>> applied = new ArrayDeque<>();
    private final Map<String, Object> bag = new HashMap<>();

    public TransactionContext(String bundleId) {
        this.bundleId = bundleId;
    }

    public String bundleId() {
        return bundleId;
    }

    public void rememberFullUrl(String fullUrl, String id) {
        if (fullUrl != null && id != null) fullUrlToPersistedId.put(fullUrl, id);
    }

    public String resolveFullUrl(String fullUrl) {
        return fullUrlToPersistedId.get(fullUrl);
    }

    public void push(TransactionEntry<?> step) {
        if (step != null) {
            applied.push(step);
        }
    }

    public Deque<TransactionEntry<?>> appliedSteps() {
        return applied;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) bag.get(key);
    }

    public void put(String key, Object value) {
        bag.put(key, value);
    }
}