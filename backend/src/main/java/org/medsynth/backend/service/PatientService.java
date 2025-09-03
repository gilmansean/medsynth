package org.medsynth.backend.service;

import io.micrometer.core.annotation.Counted;
import lombok.extern.slf4j.Slf4j;
import io.micrometer.core.annotation.Timed;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.exception.MedSynthException;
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
        log.info("Initializing PatientService with repository: {}", repositoryProvider);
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
    @Timed(value = "patient.service.save.timed", description = "Time taken to save a new patient")
    @Counted(value = "patient.service.save.counted", description = "Number of times a patient was saved")
    public void savePatient(Patient patient) throws MedSynthException {
        if (patient == null || patient.getId() == null) {
            log.error("Can not save a null patient.");
            throw new MedSynthException("Can not save a null patient.");
        }
        if (dataRepository.existsById(patient.getId())) {
            log.error("Duplicate ID detected.  Use update() method instead");
            throw new MedSynthException("Duplicate ID detected.  Use update() method instead");
        }
        dataRepository.save(patient.getId(), patient);
        log.info("Saved patient with ID {}", patient.getId());
    }

    /**
     * Updates an existing Patient entity in the data repository.
     * This method verifies that the given Patient object is not null and that its ID exists in the repository.
     * If the Patient object is null or the ID does not exist, an exception is thrown.
     *
     * @param patient the Patient entity to be updated. Must not be null and must have an existing ID in the repository.
     * @throws IllegalArgumentException if the patient is null, has a null ID, or if the ID does not exist in the repository.
     */
    @Timed(value = "patient.service.update.timed", description = "Time taken to update a patient")
    @Counted(value = "patient.service.update.counted", description = "Number of times a patient was updated")
    public void updatePatient(Patient patient) throws MedSynthException {
        if (patient == null || patient.getId() == null) {
            log.error("Can not save a null patient.");
            throw new MedSynthException("Can not save a null patient.");
        }
        if (!dataRepository.existsById(patient.getId())) {
            log.error("Can not update a non existent patient.  Use save() method instead");
            throw new MedSynthException("Can not update a non existent patient.  Use save() method instead");
        }
        dataRepository.save(patient.getId(), patient);
        log.info("Updated patient with ID {}", patient.getId());
    }

    /**
     * Retrieves a Patient entity by its unique identifier.
     *
     * @param id the unique identifier of the Patient to be retrieved. Must not be null.
     * @return the Patient entity associated with the given ID, or null if no Patient is found.
     */
    @Timed(value = "patient.service.get.timed", description = "Time taken to retrieve a patient by ID")
    @Counted(value = "patient.service.get.counted", description = "Number of times a patient was retrieved")
    public Patient getPatient(String id) {
        return dataRepository.findById(id);
    }

    /**
     * Retrieves a list of all Patient entities stored in the data repository.
     *
     * @return a list containing all Patient entities, or an empty list if no patients are found.
     */
    @Timed(value = "patient.service.list.timed", description = "Time taken to list all patients")
    @Counted(value = "patient.service.list.counted", description = "Number of times a patient list was retrieved")
    public List<Patient> listPatients() {
        return dataRepository.findAll();
    }

    /**
     * Deletes a Patient entity from the data repository based on the unique identifier provided.
     *
     * @param id the unique identifier of the Patient to be deleted. Must not be null.
     */
    @Timed(value = "patient.service.delete.timed", description = "Time taken to delete a patient by ID")
    @Counted(value = "patient.service.delete.counted", description = "Number of times a patient was deleted")
    public void deletePatient(String id) {
        dataRepository.deleteById(id);
    }

}
