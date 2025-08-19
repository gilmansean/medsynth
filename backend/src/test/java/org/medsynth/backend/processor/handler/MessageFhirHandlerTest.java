package org.medsynth.backend.processor.handler;

import ca.uhn.fhir.context.FhirContext;
import io.github.linuxforhealth.hl7.HL7ToFHIRConverter;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.TestUtils;
import org.medsynth.backend.processor.MessageProcessor;
import org.medsynth.backend.processor.plan.EntryIntent;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.*;

@SpringBootTest
class MessageFhirHandlerTest {

    @Autowired
    private MessageProcessor messageProcessor;

    @MockitoBean
    private FhirPatientHandler fhirPatientHandler;

    @MockitoBean
    private FhirObservationHandler fhirObservationHandler;

    @Test
    @SuppressWarnings("unchecked")
    void testProcessHl7Message_withValidHl7MessageContainingPatient() throws Exception {
        // Arrange
        String hl7Message = TestUtils.getPatientHL7(); // Example valid HL7 message containing a Patient
        HL7ToFHIRConverter mockConverter = Mockito.mock(HL7ToFHIRConverter.class);
        FhirContext fhirContext = FhirContext.forR4();

        String fhirJson = TestUtils.getPatientJson();
        when(mockConverter.convert(hl7Message)).thenReturn(fhirJson);

        when(fhirPatientHandler.apply(any(EntryIntent.class))).thenReturn(null);

        // Act
        messageProcessor.process(hl7Message);

        // Assert
        verify(fhirPatientHandler, times(1)).apply(any(EntryIntent.class));
        verifyNoInteractions(fhirObservationHandler);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testProcessHl7Message_withValidHl7MessageContainingObservation() throws Exception {
        // Arrange
        String hl7Message = TestUtils.getObservationHL7(); // Example valid HL7 message containing an Observation
        HL7ToFHIRConverter mockConverter = Mockito.mock(HL7ToFHIRConverter.class);
        FhirContext fhirContext = FhirContext.forR4();

        String fhirJson = TestUtils.getPatientJson();
        when(mockConverter.convert(hl7Message)).thenReturn(fhirJson);

        when(fhirObservationHandler.apply(any(EntryIntent.class))).thenReturn(null);

        // Act
        messageProcessor.process(hl7Message);

        // Assert
        verify(fhirObservationHandler, times(2)).apply(any(EntryIntent.class));
        verify(fhirPatientHandler, times(1)).apply(any(EntryIntent.class));
    }

    @Test
    void testProcessHl7Message_withEmptyHl7Message() throws Exception {
        // Arrange
        String hl7Message = TestUtils.getEmptyBundleHL7(); // Example valid, but producing an empty bundle
        HL7ToFHIRConverter mockConverter = Mockito.mock(HL7ToFHIRConverter.class);
        FhirContext fhirContext = FhirContext.forR4();

        String fhirJson = "{ \"resourceType\": \"Bundle\", \"entry\": [] }";
        when(mockConverter.convert(hl7Message)).thenReturn(fhirJson);

        // Act
        messageProcessor.process(hl7Message);

        // Assert
        verifyNoInteractions(fhirPatientHandler);
        verifyNoInteractions(fhirObservationHandler);
    }
}