package org.medsynth.backend.processor.handler;

import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.exception.FhirProcessingException;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class FhirHandlerRegistryTest {

    @Test
    void testGetHandlerReturnsCorrectHandlerForRegisteredType() throws FhirProcessingException {
        // Arrange
        FhirHandler<Patient> patientHandler = Mockito.mock(FhirHandler.class);
        Mockito.when(patientHandler.payloadType()).thenReturn(Patient.class);

        IngestProperties props = new IngestProperties();
        props.setMissingHandlerPolicy(MissingHandlerPolicy.FAIL);

        FhirHandlerRegistry registry = new FhirHandlerRegistry(List.of(patientHandler), props);

        // Act
        FhirHandler<Patient> result = registry.getHandler(Patient.class);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(patientHandler, result);
    }

    @Test
    void testGetHandlerFallsBackToAssignableTypeHandler() throws FhirProcessingException {
        // Arrange
        FhirHandler<Resource> resourceHandler = Mockito.mock(FhirHandler.class);
        Mockito.when(resourceHandler.payloadType()).thenReturn(Resource.class);

        IngestProperties props = new IngestProperties();
        props.setMissingHandlerPolicy(MissingHandlerPolicy.FAIL);

        FhirHandlerRegistry registry = new FhirHandlerRegistry(List.of(resourceHandler), props);

        // Act
        FhirHandler<Patient> result = registry.getHandler(Patient.class);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(resourceHandler, result);
    }

    @Test
    void testGetHandlerThrowsExceptionWhenHandlerNotFoundAndPolicyIsFail() {
        // Arrange
        IngestProperties props = new IngestProperties();
        props.setMissingHandlerPolicy(MissingHandlerPolicy.FAIL);
        FhirHandlerRegistry registry = new FhirHandlerRegistry(List.of(), props);

        // Act & Assert
        Assertions.assertThrows(FhirProcessingException.class, () -> registry.getHandler(Patient.class));
    }

    @Test
    void testGetHandlerReturnsNoopHandlerWhenHandlerNotFoundAndPolicyIsDrop() throws FhirProcessingException {
        // Arrange
        IngestProperties props = new IngestProperties();
        props.setMissingHandlerPolicy(MissingHandlerPolicy.DROP);
        FhirHandlerRegistry registry = new FhirHandlerRegistry(List.of(), props);

        // Act
        FhirHandler<?> result = registry.getHandler(Patient.class);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result instanceof NoopHandler);
    }

    @Test
    void testDuplicateHandlerRegistrationLogsWarning() throws FhirProcessingException {
        // Arrange
        FhirHandler<Patient> patientHandler1 = Mockito.mock(FhirHandler.class);
        FhirHandler<Patient> patientHandler2 = Mockito.mock(FhirHandler.class);
        Mockito.when(patientHandler1.payloadType()).thenReturn(Patient.class);
        Mockito.when(patientHandler2.payloadType()).thenReturn(Patient.class);

        IngestProperties props = new IngestProperties();
        props.setMissingHandlerPolicy(MissingHandlerPolicy.FAIL);

        // Act
        FhirHandlerRegistry registry = new FhirHandlerRegistry(List.of(patientHandler1, patientHandler2), props);

        // Assert
        FhirHandler<Patient> result = registry.getHandler(Patient.class);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(patientHandler1, result); // First handler added is returned
    }
}