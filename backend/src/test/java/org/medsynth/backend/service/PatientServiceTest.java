package org.medsynth.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.medsynth.backend.repository.inmemory.InMemoryRepositoryProvider;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    private final RepositoryProvider repositoryProvider = new InMemoryRepositoryProvider();
    private final DataRepository<Patient> dataRepository = repositoryProvider.getRepository(Patient.class);
    private final PatientService patientService = new PatientService(repositoryProvider);

    @Test
    void constructor_throwsWhenRepositoryProviderReturnsNull() {
        // Arrange: mock provider to return null for Patient repository
        RepositoryProvider provider = Mockito.mock(RepositoryProvider.class);
        Mockito.when(provider.getRepository(Patient.class)).thenReturn(null);

        // Act & Assert: constructor should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> new PatientService(provider));

        // Verify interaction
        verify(provider, times(1)).getRepository(Patient.class);
    }

    @Test
    void testSavePatient_Success() throws MedSynthException {
        // Arrange
        Patient patient = createValidPatient();

        // Act
        patientService.savePatient(patient);

        // Assert
        assertEquals(patient, dataRepository.findById(patient.getId()));
    }

    private Patient createValidPatient() {
        Patient patient = new Patient();
        patient.setId(UUID.randomUUID().toString());
        patient.setFirstName("First");
        patient.setLastName("Last");
        patient.setAge(new Random().nextInt(101));
        return patient;
    }

    @Test
    void testSavePatient_NullPatient_ThrowsException() {
        // Act & Assert
        assertThrows(MedSynthException.class, () ->
                patientService.savePatient(null));
    }

    @Test
    void testFindPatientById_Success() throws MedSynthException {
        // Arrange
        Patient patient = createValidPatient();
        patientService.savePatient(patient);

        // Act
        Patient foundPatient = patientService.getPatient(patient.getId());

        // Assert
        assertEquals(patient, foundPatient);
    }

    @Test
    void testFindPatientById_NotFound() {
        // Act
        Patient foundPatient = patientService.getPatient("nonExistentId");

        // Assert
        assertNull(foundPatient);
    }

    @Test
    void testDeletePatient_Success() throws MedSynthException {
        // Arrange
        Patient patient = createValidPatient();
        patientService.savePatient(patient);

        // Act
        patientService.deletePatient(patient.getId());

        // Assert
        assertNull(dataRepository.findById(patient.getId()));
    }

    @Test
    void testDeletePatient_NotFound() {
        // Act
        patientService.deletePatient("nonExistentId");

        // Assert
        assertEquals(0, dataRepository.findAll().size());
    }

    @Test
    void testSavePatient_DuplicateId_ThrowsException() throws MedSynthException {
        // Arrange
        Patient patient1 = createValidPatient();
        Patient patient2 = createValidPatient();
        patient2.setId(patient1.getId());
        patientService.savePatient(patient1);

        // Act & Assert
        assertThrows(MedSynthException.class, () ->
                patientService.savePatient(patient2));
    }

    @Test
    void testUpdatePatient_Success() throws MedSynthException {
        // Arrange
        Patient existingPatient = createValidPatient();
        patientService.savePatient(existingPatient);

        Patient updatedPatient = new Patient();
        updatedPatient.setId(existingPatient.getId());
        updatedPatient.setFirstName("Updated"); // Assuming Patient has a name field
        updatedPatient.setAge(30); // Assuming Patient has an age field

        // Act
        patientService.updatePatient(updatedPatient);

        // Assert
        Patient foundPatient = dataRepository.findById(existingPatient.getId());
        assertEquals("Updated", foundPatient.getFirstName());
        assertEquals(30, foundPatient.getAge());
    }

    @Test
    void testUpdatePatient_NotFound_ThrowsException() {
        // Arrange
        Patient nonExistentPatient = new Patient();
        nonExistentPatient.setId("999");
        nonExistentPatient.setFirstName("Non Existent");

        // Act & Assert
        assertThrows(MedSynthException.class, () -> patientService.updatePatient(nonExistentPatient));
    }

    @Test
    void testUpdatePatient_NullPatient_ThrowsException() {
        // Act & Assert
        assertThrows(MedSynthException.class, () -> patientService.updatePatient(null));
    }

    @Test
    void testUpdatePatient_NullId_ThrowsException() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("Invalid Patient");

        // Act & Assert
        assertThrows(MedSynthException.class, () -> patientService.updatePatient(patient));
    }

    @Test
    void testUpdatePatient_DoesNotCreateNewPatient() {
        // Arrange
        Patient updatedPatient = new Patient();
        updatedPatient.setId("999"); // Non-existent ID
        updatedPatient.setFirstName("Non Existent Name");

        // Act
        assertThrows(MedSynthException.class, () -> patientService.updatePatient(updatedPatient));

        // Assert
        assertEquals(0, dataRepository.findAll().size()); // No new patients should be present
    }

    @Test
    void testGetAllPatients() throws MedSynthException {
        // Arrange
        Patient patient1 = createValidPatient();
        Patient patient2 = createValidPatient();
        patientService.savePatient(patient1);
        patientService.savePatient(patient2);

        // Act
        List<Patient> patients = patientService.listPatients();

        // Assert
        assertEquals(2, patients.size());
        assertTrue(patients.contains(patient1));
        assertTrue(patients.contains(patient2));
    }

    @Test
    void testSavePatient_MissingMandatoryFields_ThrowsException() {
        // Arrange
        Patient patient = new Patient();
        patient.setId(null);

        // Act & Assert
        assertThrows(MedSynthException.class, () ->
                patientService.savePatient(patient));
    }

    @Test
    void testSavePatient_NullId_ThrowsException() {
        // Arrange
        Patient patient = new Patient();

        // Act & Assert
        assertThrows(MedSynthException.class, () ->
                patientService.savePatient(patient));
    }

    @Test
    void testDeletePatient_ThenRetrieve() throws MedSynthException {
        // Arrange
        Patient patient = createValidPatient();
        patientService.savePatient(patient);

        // Act
        patientService.deletePatient(patient.getId());
        Patient foundPatient = patientService.getPatient(patient.getId());

        // Assert
        assertNull(foundPatient);
    }
}