package org.medsynth.backend.service;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Observation;
import org.medsynth.backend.exception.FhirProcessingException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * The ObservationService handles operations related to the Observation domain object,
 * including saving, updating, retrieving, deleting, and validating observations.
 * It uses a repository pattern for data persistence and retrieval.
 */
@Service
@Slf4j
public class ObservationService {

    private final DataRepository<Observation> observationRepository;

    public ObservationService(RepositoryProvider repositoryProvider) {
        log.info("Initializing ObservationService with repository: {}", repositoryProvider);
        // Retrieve the repository for the Observation domain object
        this.observationRepository = repositoryProvider.getRepository(Observation.class);
    }

    /**
     * Saves a new Observation.
     *
     * @param observation The observation to save.
     */
    @Timed(value = "observation.service.save.timed", description = "Time taken to save a new observation")
    @Counted(value = "observation.service.save.counted", description = "Number of times an observation was saved")
    public void saveObservation(Observation observation) throws MedSynthException {
        validateObservation(observation);

        if (observationRepository.findById(observation.getId()) != null) {
            log.error("Observation with ID {} already exists.", observation.getId());
            throw new MedSynthException(
                    String.format("Observation with ID %s already exists.", observation.getId())
            );
        }

        observationRepository.save(observation.getId(), observation);
        log.info("Saved Observation with ID {}", observation.getId());
    }

    /**
     * Validates the Observation object to ensure it has necessary details.
     *
     * @param observation The observation to validate.
     */
    private void validateObservation(Observation observation) throws MedSynthException {
        if (observation == null) {
            log.error("Observation cannot be null.");
            throw new MedSynthException("Observation cannot be null.");
        }
        if (observation.getId() == null || observation.getId().isEmpty()) {
            log.error("Observation ID cannot be null or empty.");
            throw new MedSynthException("Observation ID cannot be null or empty.");
        }
        // Add more validations as necessary (e.g., timestamp, description)
    }

    /**
     * Updates an existing Observation.
     *
     * @param observation The observation to update.
     */
    @Timed(value = "observation.service.update.timed", description = "Time taken to update an observation")
    @Counted(value = "observation.service.update.counted", description = "Number of times an observation was updated")
    public void updateObservation(Observation observation) throws MedSynthException {
        validateObservation(observation);

        Observation existingObservation = observationRepository.findById(observation.getId());
        if (existingObservation == null) {
            log.error("Observation with ID {} not found.", observation.getId());
            throw new MedSynthException(
                    String.format("Observation with ID %s not found.", observation.getId())
            );
        }

        observationRepository.save(observation.getId(), observation); // Overwrite the existing observation
        log.info("Updated Observation with ID {}", observation.getId());
    }

    /**
     * Finds an Observation by its ID.
     *
     * @param id The ID of the observation to retrieve.
     * @return The Observation if found, or null otherwise.
     */
    @Timed(value = "observation.service.get.timed", description = "Time taken to retrieve an observation by ID")
    @Counted(value = "observation.service.get.counted", description = "Number of times an observation was retrieved")
    public Observation findObservationById(String id) {
        Objects.requireNonNull(id, "Observation ID cannot be null.");
        return observationRepository.findById(id);
    }

    /**
     * Deletes an Observation by its ID.
     *
     * @param id The ID of the observation to delete.
     */
    @Timed(value = "observation.service.delete.timed", description = "Time taken to delete an observation by ID")
    @Counted(value = "observation.service.delete.counted", description = "Number of times an observation was deleted")
    public void deleteObservation(String id) throws MedSynthException {
        Objects.requireNonNull(id, "Observation ID cannot be null.");

        Observation existingObservation = observationRepository.findById(id);
        if (existingObservation == null) {
            throw new MedSynthException(
                    String.format("Observation with ID %s not found.", id)
            );
        }

        observationRepository.deleteById(existingObservation.getId());
        log.info("Deleted Observation with ID {}", id);
    }

    /**
     * Retrieves all Observations.
     *
     * @return A list of all observations.
     */
    @Timed(value = "observation.service.list.timed", description = "Time taken to list all observations")
    @Counted(value = "observation.service.list.counted", description = "Number of times an observation list was retrieved")
    public List<Observation> getAllObservations() {
        return observationRepository.findAll();
    }
}