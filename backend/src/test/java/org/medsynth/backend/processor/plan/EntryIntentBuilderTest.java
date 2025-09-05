package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.MessageHeader;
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

    // ... existing code ...

    @Test
    void testFromTransactionOrBatch_WithPatchRequest() {
        Bundle bundle = new Bundle();
        var entry = new BundleEntryComponent();
        entry.setResource(new Patient());
        entry.getRequest().setMethod(HTTPVerb.PATCH);
        bundle.addEntry(entry);

        var intents = EntryIntentBuilder.fromTransactionOrBatch(bundle);
        assertEquals(1, intents.size());
        var intent = intents.getFirst();
        assertEquals(Action.UPDATE, intent.action()); // PATCH maps to UPDATE
        assertEquals("PATCH", intent.eventCode());
    }

    @Test
    void testFromTransactionOrBatch_WithHeadRequest_NullActionAndSnapshot() {
        Bundle bundle = new Bundle();
        var entry = new BundleEntryComponent();
        entry.setFullUrl("urn:uuid:abc");
        entry.setResource(new Patient());
        entry.getRequest()
                .setMethod(HTTPVerb.HEAD)
                .setUrl("Patient/123")
                .setIfNoneExist("identifier=foo")
                .setIfMatch("W/\"etag\"")
                .setIfNoneMatch("*");
        bundle.addEntry(entry);

        var intents = EntryIntentBuilder.fromTransactionOrBatch(bundle);
        assertEquals(1, intents.size());
        var intent = intents.getFirst();

        // action is null for HEAD
        assertNull(intent.action());
        assertEquals("HEAD", intent.eventCode());
        assertEquals("Patient", intent.resourceHint());
        assertEquals(Patient.class, intent.resourceType());
        assertEquals("urn:uuid:abc", intent.fullUrl());
        assertEquals(0, intent.index());

        // Snapshot should carry request metadata
        assertNotNull(intent.request());
        assertEquals("HEAD", intent.request().method());
        assertEquals("Patient/123", intent.request().url());
        assertEquals("identifier=foo", intent.request().ifNoneExist());
        assertEquals("W/\"etag\"", intent.request().ifMatch());
        assertEquals("*", intent.request().ifNoneMatch());
    }

    @Test
    void testFromTransactionOrBatch_MultipleEntriesIndexingAndFullUrl() {
        Bundle bundle = new Bundle();

        var e1 = new BundleEntryComponent();
        e1.setFullUrl("urn:uuid:one");
        e1.setResource(new Patient());
        e1.getRequest().setMethod(HTTPVerb.POST);
        bundle.addEntry(e1);

        var e2 = new BundleEntryComponent();
        e2.setFullUrl("urn:uuid:two");
        e2.setResource(new Patient());
        e2.getRequest().setMethod(HTTPVerb.DELETE);
        bundle.addEntry(e2);

        var intents = EntryIntentBuilder.fromTransactionOrBatch(bundle);
        assertEquals(2, intents.size());

        assertEquals("urn:uuid:one", intents.get(0).fullUrl());
        assertEquals(0, intents.get(0).index());
        assertEquals(Action.SAVE, intents.get(0).action());

        assertEquals("urn:uuid:two", intents.get(1).fullUrl());
        assertEquals(1, intents.get(1).index());
        assertEquals(Action.DELETE, intents.get(1).action());
    }

    @Test
    void testFromMessage_SkipsMessageHeaderAndNullResource() {
        Bundle b = new Bundle();

        // MessageHeader should yield UNKNOWN with message-skip
        var e1 = new BundleEntryComponent();
        e1.setFullUrl("urn:mh");
        e1.setResource(new MessageHeader());
        b.addEntry(e1);

        // null resource also yields UNKNOWN with message-skip
        var e2 = new BundleEntryComponent();
        e2.setFullUrl("urn:null");
        b.addEntry(e2);

        var intents = EntryIntentBuilder.fromMessage(b);
        assertEquals(2, intents.size());

        var i1 = intents.get(0);
        assertEquals(Action.UNKNOWN, i1.action());
        assertNull(i1.resourceType());
        assertEquals("message-skip", i1.eventCode());
        assertNull(i1.resourceHint());
        assertNull(i1.resource());
        assertEquals("urn:mh", i1.fullUrl());
        assertEquals(0, i1.index());

        var i2 = intents.get(1);
        assertEquals(Action.UNKNOWN, i2.action());
        assertNull(i2.resourceType());
        assertEquals("message-skip", i2.eventCode());
        assertNull(i2.resourceHint());
        assertNull(i2.resource());
        assertEquals("urn:null", i2.fullUrl());
        assertEquals(1, i2.index());
    }

    @Test
    void testFromMessage_WithPatientBecomesUpsert() {
        Bundle b = new Bundle();

        var e = new BundleEntryComponent();
        e.setFullUrl("urn:patient");
        e.setResource(new Patient());
        b.addEntry(e);

        var intents = EntryIntentBuilder.fromMessage(b);
        assertEquals(1, intents.size());

        var i = intents.getFirst();
        assertEquals(Action.SAVE, i.action());
        assertEquals(Patient.class, i.resourceType());
        assertEquals("message-upsert", i.eventCode());
        assertEquals("Patient", i.resourceHint());
        assertNotNull(i.resource());
        assertEquals("urn:patient", i.fullUrl());
        assertEquals(0, i.index());
    }

    @Test
    void testHeuristicUpserts_NullResourceAndWithResource() {
        Bundle b = new Bundle();

        var e1 = new BundleEntryComponent();
        e1.setFullUrl("urn:empty");
        // no resource
        b.addEntry(e1);

        var e2 = new BundleEntryComponent();
        e2.setFullUrl("urn:patient");
        e2.setResource(new Patient());
        b.addEntry(e2);

        var intents = EntryIntentBuilder.heuristicUpserts(b);
        assertEquals(2, intents.size());

        var i1 = intents.get(0);
        assertEquals(Action.UNKNOWN, i1.action());
        assertNull(i1.resourceType());
        assertEquals("none", i1.eventCode());
        assertNull(i1.resourceHint());
        assertNull(i1.resource());
        assertEquals("urn:empty", i1.fullUrl());
        assertEquals(0, i1.index());

        var i2 = intents.get(1);
        assertEquals(Action.SAVE, i2.action());
        assertEquals(Patient.class, i2.resourceType());
        assertEquals("heuristic-upsert", i2.eventCode());
        assertEquals("Patient", i2.resourceHint());
        assertNotNull(i2.resource());
        assertEquals("urn:patient", i2.fullUrl());
        assertEquals(1, i2.index());
    }

    @Test
    void testEntryIntent_isNotExecutableCoversUnknownAndNulls() {
        // Unknown action should be not executable
        var unknown = new EntryIntent<>(Action.UNKNOWN, Patient.class, "x", "Patient", new Patient(), null, null, 0);
        assertTrue(unknown.isNotExecutable());

        // Null resource should be not executable
        var nullRes = new EntryIntent<>(Action.SAVE, Patient.class, "x", "Patient", null, null, null, 1);
        assertTrue(nullRes.isNotExecutable());

        // Null resourceType should be not executable
        var nullType = new EntryIntent<>(Action.SAVE, null, "x", "Patient", new Patient(), null, null, 2);
        assertTrue(nullType.isNotExecutable());

        // Valid case should be executable
        var ok = new EntryIntent<>(Action.SAVE, Patient.class, "x", "Patient", new Patient(), null, null, 3);
        assertFalse(ok.isNotExecutable());
    }

}