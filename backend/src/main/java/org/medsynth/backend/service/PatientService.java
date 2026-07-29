package org.medsynth.backend.service;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.dto.PatientQuery;
import org.medsynth.backend.dto.PatientsResponseDto;
import org.medsynth.backend.exception.InvalidRequestException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.exception.ResourceNotFoundException;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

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
    public Patient savePatient(Patient patient) throws MedSynthException {
        if (patient == null) {
            log.error("Can not save a null patient.");
            throw new MedSynthException("Can not save a null patient.");
        }
        validatePatient(patient);
        if (patient.getId() == null || patient.getId().isBlank()) {
            patient.setId(UUID.randomUUID().toString());
        }
        if (dataRepository.existsById(patient.getId())) {
            log.error("Duplicate ID detected.  Use update() method instead");
            throw new MedSynthException("Duplicate ID detected.  Use update() method instead");
        }
        dataRepository.save(patient.getId(), patient);
        log.info("Saved patient with ID {}", patient.getId());
        return patient;
    }

    private void validatePatient(Patient patient) throws MedSynthException {
        if (patient.getFirstName() == null
                || patient.getFirstName().isBlank()
                || patient.getLastName() == null
                || patient.getLastName().isBlank()
                || patient.getAge() == null
                || patient.getAge() < 0
                || patient.getGender() == null
                || patient.getGender().isBlank()) {
            throw new MedSynthException("Patient must include a name, non-negative age, and gender.");
        }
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
        validatePatient(patient);
        if (!dataRepository.existsById(patient.getId())) {
            log.error("Can not update a non existent patient.  Use save() method instead");
            throw new MedSynthException("Can not update a non existent patient.  Use save() method instead");
        }
        dataRepository.save(patient.getId(), patient);
        log.info("Updated patient with ID {}", patient.getId());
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
     * Filters and paginates patients according to the public API contract.
     */
    public PatientsResponseDto searchPatients(PatientQuery query) {
        validateQuery(query);
        String normalizedName = query.name() == null
                ? null
                : query.name().trim().toLowerCase(Locale.ROOT);

        List<PatientDto> matches = dataRepository.findAll().stream()
                .filter(patient -> query.ageMin() == null
                        || (patient.getAge() != null && patient.getAge() >= query.ageMin()))
                .filter(patient -> query.ageMax() == null
                        || (patient.getAge() != null && patient.getAge() <= query.ageMax()))
                .filter(patient -> normalizedName == null
                        || normalizedName.isBlank()
                        || fullName(patient).contains(normalizedName))
                .filter(patient -> query.gender() == null
                        || (patient.getGender() != null
                        && patient.getGender().equalsIgnoreCase(query.gender())))
                .map(Patient::toDto)
                .toList();

        if (matches.isEmpty()) {
            return new PatientsResponseDto(List.of(), 0, query.page(), query.pageSize());
        }

        long requestedOffset = (long) (query.page() - 1) * query.pageSize();
        if (requestedOffset >= matches.size()) {
            throw new InvalidRequestException("Requested page is outside the available result set.");
        }
        int fromIndex = (int) requestedOffset;
        int toIndex = Math.min(fromIndex + query.pageSize(), matches.size());
        return new PatientsResponseDto(
                matches.subList(fromIndex, toIndex),
                matches.size(),
                query.page(),
                query.pageSize()
        );
    }

    private void validateQuery(PatientQuery query) {
        if (query == null
                || query.page() < 1
                || query.pageSize() < 1
                || query.pageSize() > 100
                || (query.ageMin() != null && query.ageMin() < 0)
                || (query.ageMax() != null && query.ageMax() < 0)
                || (query.ageMin() != null
                && query.ageMax() != null
                && query.ageMin() > query.ageMax())) {
            throw new InvalidRequestException("Invalid patient search or pagination parameters.");
        }
    }

    private String fullName(Patient patient) {
        return ((patient.getFirstName() == null ? "" : patient.getFirstName())
                + " "
                + (patient.getLastName() == null ? "" : patient.getLastName()))
                .toLowerCase(Locale.ROOT);
    }

    public Patient requirePatient(String id) {
        Patient patient = getPatient(id);
        if (patient == null) {
            throw new ResourceNotFoundException("Patient '%s' was not found.".formatted(id));
        }
        return patient;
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
