package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntryIntentBuilderTest {

    @Test
    void testFromTransactionOrBatch_WithEmptyBundle() {
        Bundle bundle = new Bundle();

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFromTransactionOrBatch_WithPostRequest() {
        Bundle bundle = new Bundle();
        BundleEntryComponent entry = new BundleEntryComponent();
        entry.setResource(new Patient());
        entry.getRequest().setMethod(HTTPVerb.POST);
        bundle.addEntry(entry);

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertEquals(1, result.size());
        EntryIntent<? extends Resource> intent = result.getFirst();
        assertEquals(Action.SAVE, intent.action());
        assertEquals(Patient.class, intent.resourceType());
        assertEquals("POST", intent.eventCode());
        assertEquals("Patient", intent.resourceHint());
        assertNotNull(intent.resource());
    }

    @Test
    void testFromTransactionOrBatch_WithPutRequest() {
        Bundle bundle = new Bundle();
        BundleEntryComponent entry = new BundleEntryComponent();
        entry.setResource(new Patient());
        entry.getRequest().setMethod(HTTPVerb.PUT);
        bundle.addEntry(entry);

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertEquals(1, result.size());
        EntryIntent<? extends Resource> intent = result.getFirst();
        assertEquals(Action.UPDATE, intent.action());
        assertEquals(Patient.class, intent.resourceType());
        assertEquals("PUT", intent.eventCode());
        assertEquals("Patient", intent.resourceHint());
        assertNotNull(intent.resource());
    }

    @Test
    void testFromTransactionOrBatch_WithDeleteRequest() {
        Bundle bundle = new Bundle();
        BundleEntryComponent entry = new BundleEntryComponent();
        entry.setResource(new Patient());
        entry.getRequest().setMethod(HTTPVerb.DELETE);
        bundle.addEntry(entry);

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertEquals(1, result.size());
        EntryIntent<? extends Resource> intent = result.getFirst();
        assertEquals(Action.DELETE, intent.action());
        assertEquals(Patient.class, intent.resourceType());
        assertEquals("DELETE", intent.eventCode());
        assertEquals("Patient", intent.resourceHint());
        assertNotNull(intent.resource());
    }

    @Test
    void testFromTransactionOrBatch_WithNullRequest() {
        Bundle bundle = new Bundle();
        BundleEntryComponent entry = new BundleEntryComponent();
        entry.setResource(new Patient());
        bundle.addEntry(entry);

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertEquals(1, result.size());
        EntryIntent<? extends Resource> intent = result.getFirst();
        assertEquals(Action.UNKNOWN, intent.action());
        assertEquals(Patient.class, intent.resourceType());
        assertEquals("none", intent.eventCode());
        assertEquals("Patient", intent.resourceHint());
        assertNotNull(intent.resource());
    }

    @Test
    void testFromTransactionOrBatch_WithNullResource() {
        Bundle bundle = new Bundle();
        BundleEntryComponent entry = new BundleEntryComponent();
        entry.getRequest().setMethod(HTTPVerb.GET);
        bundle.addEntry(entry);

        List<EntryIntent<? extends Resource>> result = EntryIntentBuilder.fromTransactionOrBatch(bundle);

        assertEquals(1, result.size());
        EntryIntent<? extends Resource> intent = result.getFirst();
        assertEquals(Action.RETRIEVE, intent.action());
        assertNull(intent.resourceType());
        assertEquals("GET", intent.eventCode());
        assertNull(intent.resourceHint());
        assertNull(intent.resource());
    }
}