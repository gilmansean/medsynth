package org.medsynth.backend.dto;

/**
 * Search and pagination criteria for patient listings.
 */
public record PatientQuery(int page,
                           int pageSize,
                           Integer ageMin,
                           Integer ageMax,
                           String name,
                           String gender) {
}
