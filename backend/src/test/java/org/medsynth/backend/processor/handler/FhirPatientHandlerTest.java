package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.processor.plan.Action;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.medsynth.backend.processor.plan.Operation;
import org.medsynth.backend.processor.plan.StepStatus;
import org.medsynth.backend.processor.plan.TransactionEntry;
import org.medsynth.backend.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringBootTest
class FhirPatientHandlerTest {

    @MockitoBean
    private PatientService patientService;

    @Autowired
    private FhirPatientHandler fhirPatientHandler;

    @Test
    void testHandlePatient_withSaveAction() throws Exception {
        // Arrange
        Patient mockFhirPatient = createMockFhirPatient();

        // Act
        doNothing().when(patientService).savePatient(any());
        fhirPatientHandler.apply(getEntryIntent(mockFhirPatient, Action.SAVE));

        // Assert
        verify(patientService, times(1)).savePatient(any());
    }

    private Patient createMockFhirPatient() {
        Patient patient = new Patient();
        patient.setId("1");
        patient.addName().setFamily("Doe").addGiven("John");
        patient.setGender(org.hl7.fhir.r4.model.Enumerations.AdministrativeGender.MALE);
        patient.setBirthDate(new java.util.Date(java.time.LocalDate.of(1985, 5, 15)
                .atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()));
        return patient;
    }

    private static EntryIntent<Patient> getEntryIntent(Patient mockFhirPatient, Action action) {
        return new EntryIntent<>(action, Patient.class, null, null, mockFhirPatient, null, null, 0);
    }

    @Test
    void testHandlePatient_withUpdateAction() throws Exception {
        // Arrange
        Patient mockFhirPatient = createMockFhirPatient();

        // Act
        doNothing().when(patientService).updatePatient(any());
        fhirPatientHandler.apply(getEntryIntent(mockFhirPatient, Action.UPDATE));

        // Assert
        verify(patientService, times(1)).updatePatient(any());
    }

    @Test
    void testHandlePatient_withDeleteAction() throws Exception {
        // Arrange
        Patient mockFhirPatient = createMockFhirPatient();

        // Act
        doNothing().when(patientService).deletePatient(any());
        fhirPatientHandler.apply(getEntryIntent(mockFhirPatient, Action.DELETE));

        // Assert
        verify(patientService, times(1)).deletePatient(any());
    }

    @Test
    void testHandlePatient_withRetrieveAction() throws Exception {
        // Arrange
        Patient mockFhirPatient = createMockFhirPatient();
        when(patientService.getPatient(any())).thenReturn(org.medsynth.backend.domain.Patient.fromFhir(mockFhirPatient));

        // Act
        fhirPatientHandler.apply(getEntryIntent(mockFhirPatient, Action.RETRIEVE));

        // Assert
        verify(patientService, times(1)).getPatient(any());
    }

    @Test
    void testHandlePatient_withUnsupportedAction() {
        // Arrange
        Patient mockFhirPatient = createMockFhirPatient();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                fhirPatientHandler.apply(null) // Example unsupported action
        );

        verifyNoInteractions(patientService);
    }

    @Test
    void testHandlePatient_withNullPatient() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                fhirPatientHandler.apply(getEntryIntent(null, Action.SAVE))
        );

        verifyNoInteractions(patientService);
    }

    @Test
    void testRollback_CreateOperation() throws Exception {
        // Arrange
        Patient mockPatientAfter = createMockFhirPatient();

        TransactionEntry<Patient> transactionEntry = new TransactionEntry<>(
                Operation.CREATE,
                Patient.class,
                null,
                null,
                null,
                mockPatientAfter,
                StepStatus.APPLIED
        );

        // Act
        fhirPatientHandler.rollback(transactionEntry);

        // Assert
        verify(patientService, times(1)).deletePatient(any());
    }

    @Test
    void testRollback_UpdateOperation() throws Exception {
        // Arrange
        Patient mockPatientBefore = createMockFhirPatient();
        Patient mockPatientAfter = createMockFhirPatient();
        mockPatientAfter.addName().setFamily("Updated");

        TransactionEntry<Patient> transactionEntry = new TransactionEntry<>(
                Operation.UPDATE,
                Patient.class,
                null,
                null,
                mockPatientBefore,
                mockPatientAfter,
                StepStatus.APPLIED
        );

        // Act
        fhirPatientHandler.rollback(transactionEntry);

        // Assert
        verify(patientService, times(1)).updatePatient(any(org.medsynth.backend.domain.Patient.class));
    }

    @Test
    void testRollback_DeleteOperation() throws Exception {
        // Arrange
        Patient mockPatientBefore = createMockFhirPatient();

        TransactionEntry<Patient> transactionEntry = new TransactionEntry<>(
                Operation.DELETE,
                Patient.class,
                null,
                null,
                mockPatientBefore,
                null,
                StepStatus.APPLIED
        );

        // Act
        fhirPatientHandler.rollback(transactionEntry);

        // Assert
        verify(patientService, times(1)).savePatient(any(org.medsynth.backend.domain.Patient.class));
    }

    @Test
    void testRollback_NoopOperation() throws Exception {
        // Arrange
        TransactionEntry<Patient> transactionEntry = new TransactionEntry<>(
                Operation.NOOP,
                Patient.class,
                null,
                null,
                null,
                null,
                StepStatus.APPLIED
        );

        // Act
        fhirPatientHandler.rollback(transactionEntry);

        // Assert
        verifyNoInteractions(patientService);
    }

    @Test
    void testRollback_UnsupportedOperation() {
        // Arrange
        TransactionEntry<Patient> transactionEntry = new TransactionEntry<>(
                null, // Unsupported operation
                Patient.class,
                null,
                null,
                null,
                null,
                StepStatus.APPLIED
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> fhirPatientHandler.rollback(transactionEntry));
        verifyNoInteractions(patientService);
    }

}