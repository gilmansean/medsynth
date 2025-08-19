package org.medsynth.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for managing Patient entities. Provides functionality for creating, updating, retrieving,
 * listing, and deleting patients using a repository abstraction.
 * <p>
 * This service relies on a {@link DataRepository} for persistence and enforces validation rules on operations to
 * ensure data integrity and correctness.
 */
@Service
@Slf4j
public class PatientService {
    private final DataRepository<Patient> dataRepository;

    public PatientService(RepositoryProvider repositoryProvider) {
        this.dataRepository = repositoryProvider.getRepository(Patient.class);
        if (this.dataRepository == null) {
            log.error("No data repository found");
            throw new IllegalArgumentException("No data repository found");
        }
    }

    /**
     * Saves a new Patient entity to the data repository.
     * This method validates the Patient object to ensure it is not null and that the ID is unique.
     * If the Patient object is null or the ID already exists, an exception is thrown.
     *
     * @param patient the Patient entity to be saved. Must not be null, and must have a unique ID.
     * @throws IllegalArgumentException if the patient is null, has a null ID, or if the ID already exists in the repository.
     */
    public void savePatient(Patient patient) {
        if (patient == null || patient.getId() == null) {
            log.error("Can not save a null patient.");
            throw new IllegalArgumentException("Can not save a null patient.");
        }
        if (dataRepository.existsById(patient.getId())) {
            log.error("Duplicate ID detected.  Use update() method instead");
            throw new IllegalArgumentException("Duplicate ID detected.  Use update() method instead");
        }
        dataRepository.save(patient.getId(), patient);
    }

    /**
     * Updates an existing Patient entity in the data repository.
     * This method verifies that the given Patient object is not null and that its ID exists in the repository.
     * If the Patient object is null or the ID does not exist, an exception is thrown.
     *
     * @param patient the Patient entity to be updated. Must not be null and must have an existing ID in the repository.
     * @throws IllegalArgumentException if the patient is null, has a null ID, or if the ID does not exist in the repository.
     */
    public void updatePatient(Patient patient) {
        if (patient == null || patient.getId() == null) {
            log.error("Can not save a null patient.");
            throw new IllegalArgumentException("Can not save a null patient.");
        }
        if (!dataRepository.existsById(patient.getId())) {
            log.error("Can not update a non existent patient.  Use save() method instead");
            throw new IllegalArgumentException("Can not update a non existent patient.  Use save() method instead");
        }
        dataRepository.save(patient.getId(), patient);
    }

    /**
     * Retrieves a Patient entity by its unique identifier.
     *
     * @param id the unique identifier of the Patient to be retrieved. Must not be null.
     * @return the Patient entity associated with the given ID, or null if no Patient is found.
     */
    public Patient getPatient(String id) {
        return dataRepository.findById(id);
    }

    /**
     * Retrieves a list of all Patient entities stored in the data repository.
     *
     * @return a list containing all Patient entities, or an empty list if no patients are found.
     */
    public List<Patient> listPatients() {
        return dataRepository.findAll();
    }

    /**
     * Deletes a Patient entity from the data repository based on the unique identifier provided.
     *
     * @param id the unique identifier of the Patient to be deleted. Must not be null.
     */
    public void deletePatient(String id) {
        dataRepository.deleteById(id);
    }
}
