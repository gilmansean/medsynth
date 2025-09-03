package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.MessageHeader;
import org.hl7.fhir.r4.model.Resource;

import java.util.ArrayList;
import java.util.List;

/**
 * EntryIntentBuilder provides utility methods to construct a list of {@link EntryIntent}
 * objects for FHIR {@link Bundle}s based on their type (e.g., TRANSACTION, BATCH, MESSAGE, DOCUMENT, or COLLECTION).
 * It analyzes the entries in the bundle and determines the appropriate {@link Action}
 * for each resource. This allows downstream processing of resources with appropriate
 * intent and context.
 * <p>
 * This class is not instantiable and only contains static methods.
 */
public final class EntryIntentBuilder {

    private EntryIntentBuilder() {
    }

    /**
     * Processes a given FHIR Bundle and extracts a list of EntryIntent objects representing
     * the intended operations (e.g., save, update, delete) for each entry in the bundle.
     * This method interprets the request metadata for each bundle entry to determine the
     * desired action and associates it with the corresponding resource and its context.
     *
     * @param bundle the FHIR Bundle containing the entries to be processed. The bundle may represent
     *               a TRANSACTION, BATCH, or other operation types that include entry-level requests.
     * @return a list of EntryIntent objects encapsulating the action, resource metadata, and
     * positional/contextual information for each entry in the provided bundle.
     */
    @SuppressWarnings("unchecked")
    public static List<EntryIntent<? extends Resource>> fromTransactionOrBatch(Bundle bundle) {
        List<EntryIntent<? extends Resource>> out = new ArrayList<>();
        List<Bundle.BundleEntryComponent> bundleEntry = bundle.getEntry();

        for (int index = 0; index < bundleEntry.size(); index++) {
            var entry = bundleEntry.get(index);
            var resource = entry.getResource();
            var request = entry.getRequest();

            Action action = (request == null || !request.hasMethod()) ? Action.UNKNOWN : switch (request.getMethod()) {
                case HEAD, NULL -> null;
                case POST -> Action.SAVE;
                case PUT, PATCH -> Action.UPDATE;
                case DELETE -> Action.DELETE;
                case GET -> Action.RETRIEVE;
            };

            EntryRequestSnapshot snapshot = (request == null) ? null : new EntryRequestSnapshot(
                    request.hasMethod() ? request.getMethod().toCode() : null,
                    request.getUrl(),
                    request.getIfNoneExist(),
                    request.getIfMatch(),
                    request.getIfNoneMatch()
            );

            Class<? extends Resource> clazz = (resource == null) ? null : resource.getClass();
            out.add(new EntryIntent<>(
                    action,
                    (Class<Resource>) clazz,
                    (request != null && request.hasMethod()) ? request.getMethod().toCode() : "none",
                    (resource != null) ? resource.fhirType() : null,
                    resource,
                    snapshot,
                    entry.hasFullUrl() ? entry.getFullUrl() : null,
                    index
            ));
        }
        return out;
    }

    /**
     * Converts a given FHIR Bundle into a list of EntryIntent objects, representing the intended
     * operations (e.g., save, update) for each entry within the bundle. This method specifically
     * processes MESSAGE bundles, identifying the resource and action context for each entry.
     * Entries with no actions or MessageHeader resources are skipped with a corresponding intent.
     *
     * @param bundle the FHIR Bundle containing the entries to process. Expected to be specifically a
     *               MESSAGE-type bundle, where entries represent individual resources or metadata.
     * @return a list of EntryIntent objects that encapsulate the action, resource type, resource
     * metadata, and positional information for each entry in the provided MESSAGE bundle.
     */
    @SuppressWarnings("unchecked")
    public static List<EntryIntent<? extends Resource>> fromMessage(Bundle bundle) {
        List<EntryIntent<? extends Resource>> out = new ArrayList<>();
        List<Bundle.BundleEntryComponent> bundleEntry = bundle.getEntry();

        for (int index = 0; index < bundleEntry.size(); index++) {
            var entry = bundleEntry.get(index);
            var resource = entry.getResource();
            if (resource == null || resource instanceof MessageHeader) {
                out.add(new EntryIntent<>(
                        Action.UNKNOWN, null, "message-skip", null, null, null, entry.getFullUrl(), index
                ));
                continue;
            }
            out.add(new EntryIntent<>(
                    Action.SAVE,
                    (Class<Resource>) resource.getClass(),
                    "message-upsert",
                    resource.fhirType(),
                    resource,
                    null, // no entry.request in message bundles
                    entry.hasFullUrl() ? entry.getFullUrl() : null,
                    index
            ));
        }
        return out;
    }

    /**
     * Processes the entries within a given FHIR Bundle and generates a list of EntryIntent objects
     * representing the intended actions (e.g., save or unknown) for each resource in the bundle.
     * Each entry is examined to determine its resource and the appropriate action to be performed,
     * associating additional metadata and positional information for context.
     *
     * @param b the FHIR Bundle containing entries to be processed. Each entry may or may not include
     *          a resource, and entries without resources will be assigned an UNKNOWN action.
     * @return a list of EntryIntent objects encapsulating the action, resource metadata, and
     * contextual information for each entry in the bundle.
     */
    @SuppressWarnings("unchecked")
    public static List<EntryIntent<? extends Resource>> heuristicUpserts(Bundle b) {
        List<EntryIntent<? extends Resource>> out = new ArrayList<>();
        List<Bundle.BundleEntryComponent> bundleEntry = b.getEntry();

        for (int index = 0; index < bundleEntry.size(); index++) {
            var entry = bundleEntry.get(index);
            var resource = entry.getResource();
            if (resource == null) {
                out.add(new EntryIntent<>(Action.UNKNOWN, null, "none", null, null, null, entry.getFullUrl(), index));
                continue;
            }
            out.add(new EntryIntent<>(
                    Action.SAVE,
                    (Class<Resource>) resource.getClass(),
                    "heuristic-upsert",
                    resource.fhirType(),
                    resource,
                    null,
                    entry.hasFullUrl() ? entry.getFullUrl() : null,
                    index
            ));
        }
        return out;
    }
}
