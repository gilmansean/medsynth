package org.medsynth.backend.processor.plan;


/**
 * Represents a snapshot of an entry's request metadata in the context of processing
 * FHIR bundles. This immutable record captures key details about an HTTP request
 * associated with a specific entry in a FHIR transaction or batch bundle.
 * <p>
 * The snapshot includes information about the HTTP method, request URL, and headers
 * for conditional operations, allowing for consistent interpretation and decision-making
 * during processing.
 * <p>
 * Key Characteristics:
 * - `method`: The HTTP method of the request, such as "POST", "PUT", "PATCH", "DELETE", or "GET".
 * - `url`: The request URL relative to the FHIR base (e.g., "Patient/123", "Observation").
 * - `ifNoneExist`: Conditional create header value to prevent duplicates based on search criteria.
 * - `ifMatch`: Conditional update header value (e.g., for matching specific ETags).
 * - `ifNoneMatch`: Header value for conditional requests, such as "If-None-Match: *".
 * <p>
 * Functional Role:
 * This record is utilized to provide detailed context for processing conditional requests,
 * enabling precise execution of FHIR entry operations and compliance with HTTP/FHIR transaction rules.
 * <p>
 * Immutability:
 * Being a record, this class ensures immutability, preserving the integrity of the captured
 * request metadata throughout the processing lifecycle in FHIR workflows.
 * <p>
 * Relationship:
 * Typically used as part of an {@link EntryIntent} to encapsulate the request's intent
 * along with its corresponding FHIR resource and action.
 */
public record EntryRequestSnapshot(
        String method,
        String url,
        String ifNoneExist,
        String ifMatch,
        String ifNoneMatch
) {
}