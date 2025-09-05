package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Reference;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.processor.plan.Action;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.medsynth.backend.service.ObservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringBootTest
class FhirObservationHandlerTest {

    @Autowired
    private FhirObservationHandler fhirObservationHandler;

    @MockitoBean
    private ObservationService observationService;

    @Test
    void processObservation_validObservation_shouldSaveObservation() throws Exception {
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs1");
        CodeableConcept code = new CodeableConcept();
        code.setText("Blood Pressure");
        fhirObservation.setCode(code);
        Reference subject = new Reference();
        subject.setDisplay("John Doe");
        fhirObservation.setSubject(subject);

        doNothing().when(observationService).saveObservation(any());

        EntryIntent<Observation> entryIntent = new EntryIntent<>(Action.SAVE, Observation.class, null, null, fhirObservation, null, null, 0);
        fhirObservationHandler.apply(entryIntent);

        verify(observationService, times(1)).saveObservation(any());
    }

    @Test
    void apply_UpdateObservation_ShouldCallUpdate() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs1");

        // Mock the service behavior
        doNothing().when(observationService).updateObservation(any(org.medsynth.backend.domain.Observation.class));

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.UPDATE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        fhirObservationHandler.apply(entryIntent);

        // Assert
        verify(observationService, times(1)).updateObservation(any(org.medsynth.backend.domain.Observation.class));
    }

    @Test
    void apply_DeleteObservation_ShouldCallDelete() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs1");

        // Mock the service behavior
        doNothing().when(observationService).deleteObservation(anyString());

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.DELETE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        fhirObservationHandler.apply(entryIntent);

        // Assert
        verify(observationService, times(1)).deleteObservation(fhirObservation.getId());
    }

    @Test
    void apply_RetrieveObservation_ShouldCallRetrieve() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs1");

        // Mock the service behavior
        when(observationService.findObservationById(anyString())).thenReturn(org.medsynth.backend.domain.Observation.fromFhir(fhirObservation));

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.RETRIEVE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        TransactionEntry<Observation> result = fhirObservationHandler.apply(entryIntent);

        // Assert
        verify(observationService, times(1)).findObservationById(fhirObservation.getId());
    }

    @Test
    void apply_NoopOperation_ShouldNotCallAnything() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.UNKNOWN, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        TransactionEntry<Observation> result = fhirObservationHandler.apply(entryIntent);

        // Assert
        verifyNoInteractions(observationService); // Ensure no service methods are called
        assertEquals(StepStatus.APPLIED, result.status());
    }

    @Test
    void rollback_CreateOperation_ShouldDeleteObservation() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs1");

        TransactionEntry<Observation> transactionEntry = new TransactionEntry<>(
                Operation.CREATE, Observation.class, null, null, null, fhirObservation, StepStatus.APPLIED
        );

        // Mock the service behavior
        doNothing().when(observationService).deleteObservation(any());

        // Act
        fhirObservationHandler.rollback(transactionEntry);

        // Assert
        verify(observationService).deleteObservation(fhirObservation.getId());
    }

    @Test
    void rollback_UpdateOperation_ShouldRevertUpdate() throws Exception {
        // Arrange
        Observation beforeObservation = new Observation();
        beforeObservation.setId("obs1");
        Observation afterObservation = new Observation();
        afterObservation.setId("obs1");

        TransactionEntry<Observation> transactionEntry = new TransactionEntry<>(
                Operation.UPDATE, Observation.class, null, null, beforeObservation, afterObservation, StepStatus.APPLIED
        );

        // Mock the service behavior
        doNothing().when(observationService).updateObservation(any());

        // Act
        fhirObservationHandler.rollback(transactionEntry);

        // Assert
        verify(observationService).updateObservation(any(org.medsynth.backend.domain.Observation.class));
    }

    @Test
    void rollback_DeleteOperation_ShouldRestoreObservation() throws Exception {
        // Arrange
        Observation beforeObservation = new Observation();
        beforeObservation.setId("obs1");

        TransactionEntry<Observation> transactionEntry = new TransactionEntry<>(
                Operation.DELETE, Observation.class, null, null, beforeObservation, null, StepStatus.APPLIED
        );

        // Mock the service behavior
        doNothing().when(observationService).saveObservation(any(org.medsynth.backend.domain.Observation.class));

        // Act
        fhirObservationHandler.rollback(transactionEntry);

        // Assert
        verify(observationService).saveObservation(any(org.medsynth.backend.domain.Observation.class));
    }

    @Test
    void rollback_NoopOperation_ShouldDoNothing() throws Exception {
        // Arrange
        TransactionEntry<Observation> transactionEntry = new TransactionEntry<>(
                Operation.NOOP, Observation.class, null, null, null, null, StepStatus.APPLIED
        );

        // Act
        fhirObservationHandler.rollback(transactionEntry);

        // Assert
        verifyNoInteractions(observationService);
    }

    @Test
    void apply_SaveObservation_ShouldCallFindAfterSave() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-save");
        doNothing().when(observationService).saveObservation(any());
        when(observationService.findObservationById("obs-save"))
                .thenReturn(org.medsynth.backend.domain.Observation.fromFhir(fhirObservation));

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.SAVE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        fhirObservationHandler.apply(entryIntent);

        // Assert
        verify(observationService, times(1)).saveObservation(any());
        verify(observationService, times(1)).findObservationById("obs-save");
    }

    @Test
    void apply_UpdateObservation_ShouldCallFindBeforeAndAfter() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-update");
        when(observationService.findObservationById("obs-update"))
                .thenReturn(org.medsynth.backend.domain.Observation.fromFhir(fhirObservation));
        doNothing().when(observationService).updateObservation(any());

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.UPDATE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        fhirObservationHandler.apply(entryIntent);

        // Assert
        // findObservationById is called twice: before and after update
        verify(observationService, times(2)).findObservationById("obs-update");
        verify(observationService, times(1)).updateObservation(any());
    }

    @Test
    void apply_DeleteObservation_ShouldCallFindBeforeDelete() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-del");
        when(observationService.findObservationById("obs-del"))
                .thenReturn(org.medsynth.backend.domain.Observation.fromFhir(fhirObservation));
        doNothing().when(observationService).deleteObservation("obs-del");

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.DELETE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        fhirObservationHandler.apply(entryIntent);

        // Assert
        verify(observationService, times(1)).findObservationById("obs-del");
        verify(observationService, times(1)).deleteObservation("obs-del");
    }

    @Test
    void apply_RetrieveObservation_ShouldReturnNoopWithBeforeAndAfter() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-ret");
        when(observationService.findObservationById("obs-ret"))
                .thenReturn(org.medsynth.backend.domain.Observation.fromFhir(fhirObservation));

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.RETRIEVE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act
        TransactionEntry<Observation> result = fhirObservationHandler.apply(entryIntent);

        // Assert
        assertEquals(Operation.NOOP, result.operation());
        // both snapshots should be equal FHIR representations of the same domain object
        assertEquals("obs-ret", result.beforeSnapshot().getId());
        assertEquals("obs-ret", result.afterSnapshot().getId());
        verify(observationService, times(1)).findObservationById("obs-ret");
    }

    @Test
    void apply_ServiceThrows_WrapsAsFhirHandlerException() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-ex");
        doThrow(new MedSynthException("boom")).when(observationService).saveObservation(any());

        EntryIntent<Observation> entryIntent = new EntryIntent<>(
                Action.SAVE, Observation.class, null, null, fhirObservation, null, null, 0
        );

        // Act & Assert
        assertThrows(FhirHandlerException.class, () -> fhirObservationHandler.apply(entryIntent));
    }

    @Test
    void rollback_ServiceThrows_WrapsAsFhirHandlerException() throws Exception {
        // Arrange
        Observation fhirObservation = new Observation();
        fhirObservation.setId("obs-ex-rollback");
        TransactionEntry<Observation> step = new TransactionEntry<>(
                Operation.CREATE, Observation.class, null, null, null, fhirObservation, StepStatus.APPLIED
        );
        doThrow(new MedSynthException("boom")).when(observationService).deleteObservation("obs-ex-rollback");

        // Act & Assert
        assertThrows(FhirHandlerException.class, () -> fhirObservationHandler.rollback(step));
    }

    @Test
    void payloadType_ReturnsObservationClass() {
        assertEquals(Observation.class, fhirObservationHandler.payloadType());
    }

}