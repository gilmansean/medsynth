package org.medsynth.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.medsynth.backend.domain.Observation;
import org.medsynth.backend.exception.FhirHandlerException;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.medsynth.backend.repository.inmemory.InMemoryRepositoryProvider;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ObservationServiceTest {


    private final RepositoryProvider repositoryProvider = new InMemoryRepositoryProvider();
    private final DataRepository<Observation> dataRepository = repositoryProvider.getRepository(Observation.class);
    private final ObservationService observationService = new ObservationService(repositoryProvider);

    @Test
    void testSaveObservation_validSave() throws MedSynthException {
        Observation observation = createValidObservation();

        observationService.saveObservation(observation);
        Observation foundObservation = dataRepository.findById(observation.getId());

        assertEquals(observation, foundObservation);
    }

    private Observation createValidObservation() {
        Observation observation = new Observation();
        observation.setId(UUID.randomUUID().toString());
        observation.setSubject("Sample");
        observation.setCode("TEST");
        return observation;
    }

    @Test
    void testSaveObservation_duplicateId() throws MedSynthException {
        Observation observation = createValidObservation();

        observationService.saveObservation(observation);

        MedSynthException exception = assertThrows(MedSynthException.class, () ->
                observationService.saveObservation(observation));

        assertEquals("Observation with ID " + observation.getId() + " already exists.", exception.getMessage());
    }

    @Test
    void testUpdateObservation_validUpdate() throws MedSynthException {
        Observation observation = createValidObservation();

        observationService.saveObservation(observation);
        observation.setSubject("Updated");
        observationService.updateObservation(observation);

        Observation foundObservation = dataRepository.findById(observation.getId());

        assertEquals(observation, foundObservation);
    }

    @Test
    void testUpdateObservation_notFound() {
        Observation observation = createValidObservation();

        MedSynthException exception = assertThrows(MedSynthException.class, () ->
                observationService.updateObservation(observation));

        assertEquals("Observation with ID " + observation.getId() + " not found.", exception.getMessage());
    }

    @Test
    void testFindObservationById_validId() throws MedSynthException {
        Observation observation = createValidObservation();

        observationService.saveObservation(observation);

        Observation result = observationService.findObservationById(observation.getId());

        assertNotNull(result);
        assertEquals(observation, result);
    }

    @Test
    void testFindObservationById_nullId() {
        NullPointerException exception = assertThrows(NullPointerException.class, () ->
                observationService.findObservationById(null));

        assertEquals("Observation ID cannot be null.", exception.getMessage());
    }

    @Test
    void testDeleteObservation_validDelete() throws MedSynthException {
        Observation observation = createValidObservation();

        observationService.saveObservation(observation);
        Observation result = observationService.findObservationById(observation.getId());

        assertNotNull(result);

        observationService.deleteObservation(observation.getId());

        result = observationService.findObservationById(observation.getId());
        assertNull(result);
    }

    @Test
    void testDeleteObservation_notFound() {

        MedSynthException exception = assertThrows(MedSynthException.class, () ->
                observationService.deleteObservation("1"));

        assertEquals("Observation with ID 1 not found.", exception.getMessage());
    }

    @Test
    void testGetAllObservations() throws MedSynthException {
        Observation observation1 = createValidObservation();
        Observation observation2 = createValidObservation();

        observationService.saveObservation(observation1);
        observationService.saveObservation(observation2);

        List<Observation> observations = observationService.getAllObservations();

        assertEquals(2, observations.size());
        assertTrue(observations.contains(observation1));
        assertTrue(observations.contains(observation2));
    }

    @Test
    void testSaveObservation_withNullObservation() {
        // Act and Assert
        assertThrows(MedSynthException.class, () -> observationService.saveObservation(null),
                "Expected IllegalArgumentException for null Observation");
    }

    @Test
    void testSaveObservation_withNullObservationId() {
        // Arrange
        Observation observation = new Observation();
        observation.setId(null); // Simulate invalid input without ID

        // Act and Assert
        assertThrows(MedSynthException.class, () -> observationService.saveObservation(observation),
                "Expected IllegalArgumentException for Observation with null ID");
    }

}
