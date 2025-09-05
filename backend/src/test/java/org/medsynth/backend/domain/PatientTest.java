package org.medsynth.backend.domain;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.dto.PatientDto;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    /**
     * Tests the static `fromDto` method in the `Patient` class.
     * This method converts a `PatientDto` object to a `Patient` object.
     */

    @Test
    void testFromDto_validDto_returnsPatient() {
        // Arrange
        PatientDto dto = new PatientDto("1", "John", "Doe", 25, "male");

        // Act
        Patient patient = Patient.fromDto(dto);

        // Assert
        assertNotNull(patient, "The resulting Patient object should not be null");
        assertEquals("1", patient.getId(), "ID should be correctly mapped");
        assertEquals("John", patient.getFirstName(), "First name should be correctly mapped");
        assertEquals("Doe", patient.getLastName(), "Last name should be correctly mapped");
        assertEquals(25, patient.getAge(), "Age should be correctly mapped");
        assertEquals("male", patient.getGender(), "Gender should be correctly mapped");
    }

    @Test
    void testFromDto_nullDto_throwsIllegalArgumentException() {
        // Arrange
        PatientDto dto = null;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                Patient.fromDto(dto), "Passing null should throw IllegalArgumentException");
        assertEquals("PatientDto cannot be null", exception.getMessage(), "Exception message should match expected value");
    }

    @Test
    void testFromDto_emptyFieldsInDto_createsPatientWithEmptyFields() {
        // Arrange
        PatientDto dto = new PatientDto("", "", "", 0, "");

        // Act
        Patient patient = Patient.fromDto(dto);

        // Assert
        assertNotNull(patient, "The resulting Patient object should not be null");
        assertEquals("", patient.getId(), "Empty ID should be handled correctly");
        assertEquals("", patient.getFirstName(), "Empty first name should be handled correctly");
        assertEquals("", patient.getLastName(), "Empty last name should be handled correctly");
        assertEquals(0, patient.getAge(), "Age of 0 should be handled correctly");
        assertEquals("", patient.getGender(), "Empty gender should be handled correctly");
    }

    @Test
    void testFromDto_partialDto_populatesCorrectly() {
        // Arrange
        PatientDto dto = new PatientDto("2", "Alice", "Smith", null, null);

        // Act
        Patient patient = Patient.fromDto(dto);

        // Assert
        assertNotNull(patient, "The resulting Patient object should not be null");
        assertEquals("2", patient.getId(), "ID should be correctly mapped");
        assertEquals("Alice", patient.getFirstName(), "First name should be correctly mapped");
        assertEquals("Smith", patient.getLastName(), "Last name should be correctly mapped");
        assertNull(patient.getAge(), "Null age should be handled as null");
        assertNull(patient.getGender(), "Null gender should be handled as null");
    }
}