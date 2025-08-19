package org.medsynth.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Observation;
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
        // Retrieve the repository for the Observation domain object
        this.observationRepository = repositoryProvider.getRepository(Observation.class);
    }

    /**
     * Saves a new Observation.
     *
     * @param observation The observation to save.
     */
    public void saveObservation(Observation observation) {
        validateObservation(observation);

        if (observationRepository.findById(observation.getId()) != null) {
            log.error("Observation with ID {} already exists.", observation.getId());
            throw new IllegalArgumentException(
                    String.format("Observation with ID %s already exists.", observation.getId())
            );
        }

        observationRepository.save(observation.getId(), observation);
    }

    /**
     * Validates the Observation object to ensure it has necessary details.
     *
     * @param observation The observation to validate.
     */
    private void validateObservation(Observation observation) {
        if (observation == null) {
            log.error("Observation cannot be null.");
            throw new IllegalArgumentException("Observation cannot be null.");
        }
        if (observation.getId() == null || observation.getId().isEmpty()) {
            log.error("Observation ID cannot be null or empty.");
            throw new IllegalArgumentException("Observation ID cannot be null or empty.");
        }
        // Add more validations as necessary (e.g., timestamp, description)
    }

    /**
     * Updates an existing Observation.
     *
     * @param observation The observation to update.
     */
    public void updateObservation(Observation observation) {
        validateObservation(observation);

        Observation existingObservation = observationRepository.findById(observation.getId());
        if (existingObservation == null) {
            log.error("Observation with ID {} not found.", observation.getId());
            throw new IllegalArgumentException(
                    String.format("Observation with ID %s not found.", observation.getId())
            );
        }

        observationRepository.save(observation.getId(), observation); // Overwrite the existing observation
    }

    /**
     * Finds an Observation by its ID.
     *
     * @param id The ID of the observation to retrieve.
     * @return The Observation if found, or null otherwise.
     */
    public Observation findObservationById(String id) {
        Objects.requireNonNull(id, "Observation ID cannot be null.");
        return observationRepository.findById(id);
    }

    /**
     * Deletes an Observation by its ID.
     *
     * @param id The ID of the observation to delete.
     */
    public void deleteObservation(String id) {
        Objects.requireNonNull(id, "Observation ID cannot be null.");

        Observation existingObservation = observationRepository.findById(id);
        if (existingObservation == null) {
            throw new IllegalArgumentException(
                    String.format("Observation with ID %s not found.", id)
            );
        }

        observationRepository.deleteById(existingObservation.getId());
    }

    /**
     * Retrieves all Observations.
     *
     * @return A list of all observations.
     */
    public List<Observation> getAllObservations() {
        return observationRepository.findAll();
    }
}