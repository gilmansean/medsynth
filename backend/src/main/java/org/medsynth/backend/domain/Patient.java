package org.medsynth.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.repository.DataObject;

import java.time.LocalDate;
import java.time.Period;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Patient extends DataObject {

    // Getters and Setters
    private String id;
    private String firstName;
    private String lastName;
    private int age;
    private String gender;

    public static Patient fromDto(PatientDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("PatientDto cannot be null");
        }
        return new Patient(
                dto.getId(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getAge(),
                dto.getGender()
        );
    }

    public static org.hl7.fhir.r4.model.Patient toFhirPatient(Patient origionalPatient) {
        if (origionalPatient == null) {
            return null;
        }
        org.hl7.fhir.r4.model.Patient fhirPatient = new org.hl7.fhir.r4.model.Patient();
        fhirPatient.setId(origionalPatient.getId());
        fhirPatient.addName().setFamily(origionalPatient.getLastName()).addGiven(origionalPatient.getFirstName());
        fhirPatient.setGender(org.hl7.fhir.r4.model.Enumerations.AdministrativeGender.fromCode(origionalPatient.getGender()));
        return fhirPatient;
    }

    public static Patient fromFhir(org.hl7.fhir.r4.model.Patient fhirPatient) {
        if (fhirPatient == null) {
            throw new IllegalArgumentException("FHIR Patient cannot be null");
        }

        Patient patient = new Patient();
        patient.setId(fhirPatient.getId());
        if (fhirPatient.getName() != null && !fhirPatient.getName().isEmpty()) {
            patient.setFirstName(fhirPatient.getName().getFirst().getGivenAsSingleString());
            patient.setLastName(fhirPatient.getName().getFirst().getFamily());
        }
        patient.setAge(calculateAge(fhirPatient));
        patient.setGender(fhirPatient.getGender().toCode());
        return patient;
    }

    private static Integer calculateAge(org.hl7.fhir.r4.model.Patient fhirPatient) {
        if (fhirPatient == null || fhirPatient.getBirthDate() == null) {
            return null; // Return null if patient or birthDate is not set
        }

        // Extract the birth date
        LocalDate birthDate = fhirPatient.getBirthDate()
                .toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        // Get today's date
        LocalDate today = LocalDate.now();

        // Calculate the age
        Period age = Period.between(birthDate, today);

        return age.getYears(); // Return the years as age
    }

    // Method to convert a Patient object to a PatientDto
    public PatientDto toDto() {
        return new PatientDto(this.id,
                this.firstName,
                this.lastName,
                this.age,
                this.gender);
    }
}