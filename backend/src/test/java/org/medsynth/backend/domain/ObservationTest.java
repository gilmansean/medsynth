package org.medsynth.backend.domain;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Reference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObservationTest {

    /**
     * Tests the fromFhir method in the Observation class, which converts a FHIR Observation object
     * into a backend Observation domain object.
     */

    @Test
    void testFromFhirValidObservation() {
        // Arrange
        org.hl7.fhir.r4.model.Observation fhirObservation = new org.hl7.fhir.r4.model.Observation();
        fhirObservation.setId("obs123");
        fhirObservation.setSubject(new Reference("Patient/patient123"));
        fhirObservation.setCode(new CodeableConcept().addCoding(new Coding().setCode("test-code")));

        // Act
        Observation result = Observation.fromFhir(fhirObservation);

        // Assert
        assertNotNull(result);
        assertEquals("obs123", result.getId());
        assertEquals("Patient/patient123", result.getSubject());
        assertEquals("test-code", result.getCode());
    }

    @Test
    void testFromFhirNullObservation() {
        // Act
        Observation result = Observation.fromFhir(null);

        // Assert
        assertNull(result);
    }

    @Test
    void testFromFhirObservationWithMissingFields() {
        // Arrange
        org.hl7.fhir.r4.model.Observation fhirObservation = new org.hl7.fhir.r4.model.Observation();
        fhirObservation.setId("obs123");

        // Act
        Observation result = Observation.fromFhir(fhirObservation);

        // Assert
        assertNotNull(result);
        assertEquals("obs123", result.getId());
        assertNull(result.getSubject());
        assertNull(result.getCode());
    }
}