package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.processor.plan.Action;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class NoopHandlerTest {

    /**
     * Test to verify the apply method in NoopHandler when warnings are enabled.
     */
    @Test
    void testApply_WithWarningsEnabled() throws FhirHandlerException {
        // Arrange
        boolean warn = true;
        NoopHandler noopHandler = new NoopHandler(warn);

        EntryIntent<Resource> mockIntent = mock(EntryIntent.class);
        when(mockIntent.resourceHint()).thenReturn("Patient");
        when(mockIntent.index()).thenReturn(1);
        when(mockIntent.fullUrl()).thenReturn("http://example.com");
        when(mockIntent.action()).thenReturn(Action.SAVE);

        // Act
        TransactionEntry<Resource> result = noopHandler.apply(mockIntent);

        // Assert
        assertNotNull(result);
        assertEquals(Operation.NOOP, result.operation());
        assertEquals(Resource.class, result.resourceType());
        assertEquals(StepStatus.APPLIED, result.status());

        verify(mockIntent).resourceHint();
        verify(mockIntent).index();
        verify(mockIntent).fullUrl();
        verify(mockIntent).action();
        verifyNoMoreInteractions(mockIntent);

    }

    /**
     * Test to verify the apply method in NoopHandler when warnings are disabled.
     */
    @Test
    void testApply_WithWarningsDisabled() throws FhirHandlerException {
        // Arrange
        boolean warn = false;
        NoopHandler noopHandler = new NoopHandler(warn);

        EntryIntent<Resource> mockIntent = mock(EntryIntent.class);
        when(mockIntent.resourceHint()).thenReturn("Observation");
        when(mockIntent.index()).thenReturn(2);
        when(mockIntent.fullUrl()).thenReturn("http://example.org");
        when(mockIntent.action()).thenReturn(Action.UPDATE);

        // Act
        TransactionEntry<Resource> result = noopHandler.apply(mockIntent);

        // Assert
        assertNotNull(result);
        assertEquals(Operation.NOOP, result.operation());
        assertEquals(Resource.class, result.resourceType());
        assertEquals(StepStatus.APPLIED, result.status());

        verify(mockIntent, times(0)).resourceHint();
        verify(mockIntent, times(0)).index();
        verify(mockIntent, times(0)).fullUrl();
        verify(mockIntent, times(0)).action();
        verifyNoMoreInteractions(mockIntent);

    }

    /**
     * Test to verify that a valid TransactionEntry is returned with null fields.
     */
    @Test
    void testApply_ReturnedTransactionEntry() throws FhirHandlerException {
        // Arrange
        boolean warn = false;
        NoopHandler noopHandler = new NoopHandler(warn);

        EntryIntent<Resource> mockIntent = mock(EntryIntent.class);
        when(mockIntent.resourceHint()).thenReturn("Procedure");
        when(mockIntent.index()).thenReturn(3);
        when(mockIntent.fullUrl()).thenReturn("http://example.net");
        when(mockIntent.action()).thenReturn(Action.DELETE);

        // Act
        TransactionEntry<Resource> result = noopHandler.apply(mockIntent);

        // Assert
        assertNotNull(result);
        assertEquals(Operation.NOOP, result.operation());
        assertEquals(Resource.class, result.resourceType());
        assertEquals(null, result.businessId());
        assertEquals(null, result.persistedId());
        assertEquals(null, result.beforeSnapshot());
        assertEquals(null, result.afterSnapshot());
        assertEquals(StepStatus.APPLIED, result.status());
    }

    @Test
    void testRollback_WithWarningsEnabled_logsWarning() throws FhirHandlerException {
        // Arrange
        boolean warn = true;
        NoopHandler noopHandler = new NoopHandler(warn);

        TransactionEntry<Resource> mockStep = mock(TransactionEntry.class);
        when(mockStep.beforeSnapshot()).thenReturn(new Patient());
        when(mockStep.operation()).thenReturn(Operation.CREATE);

        noopHandler.rollback(mockStep);

        verify(mockStep, times(3)).beforeSnapshot();
        verify(mockStep).operation();
    }

    @Test
    void testRollback_WithWarningsDisabled_noWarning() throws FhirHandlerException {
        // Arrange
        boolean warn = false;
        NoopHandler noopHandler = new NoopHandler(warn);

        TransactionEntry<Resource> mockStep = mock(TransactionEntry.class);
        when(mockStep.beforeSnapshot()).thenReturn(new Patient());
        when(mockStep.operation()).thenReturn(Operation.CREATE);

        noopHandler.rollback(mockStep);

        verify(mockStep, times(0)).beforeSnapshot();
        verify(mockStep, times(0)).operation();
    }

    @Test
    void payloadType_ReturnsPatientClass() {
        assertEquals(Resource.class, new NoopHandler(false).payloadType());
    }
}