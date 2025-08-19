package org.medsynth.backend.processor.plan;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.MessageHeader;
import org.hl7.fhir.r4.model.Meta;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BundlePlannerTest {

    @InjectMocks
    private BundlePlanner bundlePlanner;

    @Test
    void testPlanWithTransactionBundle() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.TRANSACTION);
        bundle.setTimestamp(java.util.Date.from(Instant.now()));
        bundle.getIdentifier().setValue("test-identifier");

        IngestionPlan ingestionPlan = bundlePlanner.plan(bundle);

        assertNotNull(ingestionPlan);
        assertNotNull(ingestionPlan.bundle());
        assertEquals(Bundle.BundleType.TRANSACTION, ingestionPlan.bundle().type());
        assertTrue(ingestionPlan.bundle().atomic());
        assertEquals("test-identifier", ingestionPlan.bundle().identifier());
        assertEquals(bundle.getTimestamp().toInstant(), ingestionPlan.bundle().assembledAt());
        assertFalse(ingestionPlan.bundle().hasSignature());
        assertTrue(ingestionPlan.entries().isEmpty());
    }

    @Test
    void testPlanWithMessageBundleAndEventCoding() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.MESSAGE);

        MessageHeader messageHeader = new MessageHeader();
        Coding coding = new Coding("test-system", "test-code", "test-display");
        messageHeader.setEvent(coding);

        Bundle.BundleEntryComponent entry = new Bundle.BundleEntryComponent();
        entry.setResource(messageHeader);
        bundle.addEntry(entry);

        bundle.setMeta(new Meta().addProfile("profile-1").addProfile("profile-2"));
        bundle.getSignature().setType(List.of(new Coding("test", "sig-type", null)));

        IngestionPlan ingestionPlan = bundlePlanner.plan(bundle);

        assertNotNull(ingestionPlan);
        assertNotNull(ingestionPlan.bundle());
        assertEquals(Bundle.BundleType.MESSAGE, ingestionPlan.bundle().type());
        assertFalse(ingestionPlan.bundle().atomic());
        assertNull(ingestionPlan.bundle().identifier());
        assertNull(ingestionPlan.bundle().assembledAt());
        assertTrue(ingestionPlan.bundle().hasSignature());
        assertEquals(2, ingestionPlan.bundle().profiles().size());
        assertEquals("test-system", ingestionPlan.bundle().messageEvent().getSystem());
        assertEquals("test-code", ingestionPlan.bundle().messageEvent().getCode());
    }

    @Test
    void testPlanWithMessageBundleAndUriEvent() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.MESSAGE);

        MessageHeader messageHeader = new MessageHeader();
        messageHeader.setEvent(new org.hl7.fhir.r4.model.UriType("urn:test-uri"));

        Bundle.BundleEntryComponent entry = new Bundle.BundleEntryComponent();
        entry.setResource(messageHeader);
        bundle.addEntry(entry);

        IngestionPlan ingestionPlan = bundlePlanner.plan(bundle);

        assertNotNull(ingestionPlan);
        assertNotNull(ingestionPlan.bundle());
        assertEquals(Bundle.BundleType.MESSAGE, ingestionPlan.bundle().type());
        assertNotNull(ingestionPlan.bundle().messageEvent());
        assertEquals("urn:uri", ingestionPlan.bundle().messageEvent().getSystem());
        assertEquals("urn:test-uri", ingestionPlan.bundle().messageEvent().getCode());
    }

    @Test
    void testPlanWithBatchBundleWithoutEntries() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.BATCH);

        IngestionPlan ingestionPlan = bundlePlanner.plan(bundle);

        assertNotNull(ingestionPlan);
        assertNotNull(ingestionPlan.bundle());
        assertEquals(Bundle.BundleType.BATCH, ingestionPlan.bundle().type());
        assertFalse(ingestionPlan.bundle().atomic());
        assertTrue(ingestionPlan.entries().isEmpty());
    }

    @Test
    void testPlanWithUnsupportedBundleType() {
        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.DOCUMENT);

        IngestionPlan ingestionPlan = bundlePlanner.plan(bundle);

        assertNotNull(ingestionPlan);
        assertNotNull(ingestionPlan.bundle());
        assertEquals(Bundle.BundleType.DOCUMENT, ingestionPlan.bundle().type());
        assertFalse(ingestionPlan.bundle().atomic());
        assertTrue(ingestionPlan.entries().isEmpty()); // Heuristic processing returns an empty list for DOCUMENT type
    }
}