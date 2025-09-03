package org.medsynth.backend.processor;

import ca.uhn.fhir.context.FhirContext;
import org.hl7.fhir.r4.model.Bundle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.TestUtils;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.processor.handler.FhirHandler;
import org.medsynth.backend.processor.handler.FhirHandlerRegistry;
import org.medsynth.backend.processor.plan.BundlePlanner;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

// Spring Test Context
@SpringBootTest
class MessageProcessorTest {

    private FhirHandlerRegistry fhirHandlerRegistry; // Mocked dependency
    private BundlePlanner bundlePlanner; // Real dependency
    private MessageProcessor messageProcessor; // Class under test

    @BeforeEach
    void setUp() {
        // Mock FhirHandlerRegistry
        fhirHandlerRegistry = Mockito.mock(FhirHandlerRegistry.class);

        // Real instance of the BundlePlanner
        bundlePlanner = new BundlePlanner();

        // Instantiate the class under test with a mock and real dependency
        messageProcessor = new MessageProcessor(fhirHandlerRegistry, bundlePlanner);
    }

    @Test
    void testProcessAtomicBundle() throws FhirProcessingException {
        // Use TestUtils to retrieve an atomic bundle as JSON
        String atomicBundleJson = TestUtils.getAtomicBundleJson();

        // Parse JSON into a Bundle object (example assumes a helper method for parsing)
        FhirContext fhirContext = FhirContext.forR4();
        Bundle atomicBundle = fhirContext.newJsonParser().parseResource(Bundle.class, atomicBundleJson);

        when(fhirHandlerRegistry.getHandler(any())).thenReturn(Mockito.mock(FhirHandler.class));
        // Assert no exception is thrown when processing an atomic bundle
        assertDoesNotThrow(() -> messageProcessor.process(atomicBundle));
    }

    @Test
    void testProcessNonAtomicBundle() {
        // Use TestUtils to retrieve a non-atomic bundle as JSON
        String nonAtomicBundleJson = TestUtils.getNonAtomicBundleJson();

        // Parse JSON into a Bundle object
        FhirContext fhirContext = FhirContext.forR4();
        Bundle nonAtomicBundle = fhirContext.newJsonParser().parseResource(Bundle.class, nonAtomicBundleJson);

        // Assert no exception is thrown when processing a non-atomic bundle
        assertDoesNotThrow(() -> messageProcessor.process(nonAtomicBundle));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testProcessWithMockedRegistry() throws Exception {
        // Use TestUtils to retrieve an atomic bundle and parse it
        String atomicBundleJson = TestUtils.getAtomicBundleJson();
        FhirContext fhirContext = FhirContext.forR4();
        Bundle atomicBundle = fhirContext.newJsonParser().parseResource(Bundle.class, atomicBundleJson);

        // Mock behavior of FhirHandlerRegistry when returning handlers
        when(fhirHandlerRegistry.getHandler(any())).thenReturn(Mockito.mock(FhirHandler.class));

        // Assert processing does not throw an exception with mocked handler registry
        assertDoesNotThrow(() -> messageProcessor.process(atomicBundle));

        // Verify interaction with mocked registry
        verify(fhirHandlerRegistry, atLeastOnce()).getHandler(any());
    }

    @Test
    void testProcessInvalidBundleThrowsException() {
        // Pass a null bundle to simulate invalid input
        Bundle invalidBundle = null;

        // Assert that processing an invalid bundle throws an exception
        assertThrows(Exception.class, () -> messageProcessor.process(invalidBundle));
    }
}