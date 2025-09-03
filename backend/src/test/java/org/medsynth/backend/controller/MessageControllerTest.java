package org.medsynth.backend.controller;

import org.hl7.fhir.r4.model.Bundle;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.TestUtils;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.processor.MessageProcessor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.zip.DataFormatException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessageController.class)
public class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private MessageProcessor messageProcessor;

    // Test: Upload valid FHIR bundle
    @Test
    void testUploadFhirBundle_Valid() throws Exception {
        // Mock the response from service
        Mockito.doNothing().when(messageProcessor).process(Mockito.anyString());

        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content(TestUtils.getPatientJson()))
                .andExpect(status().isCreated()) // Expect 201 Created
                .andExpect(content().string("FHIR bundle uploaded successfully."));
    }

    // Test: Upload invalid FHIR bundle
    @Test
    void testUploadFhirBundle_Invalid() throws Exception {
        // Mock the service to throw validation error
        Mockito.doThrow(new IllegalArgumentException("Invalid FHIR bundle format"))
                .when(messageProcessor).process(Mockito.any(Bundle.class));

        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content("""
                                {
                                    "invalid": "data"
                                }
                                """))
                .andExpect(status().isBadRequest()) // Expect 400 Bad Request
                .andExpect(content().string("Invalid FHIR bundle provided."));
    }

    // Test: Upload valid HL7 message
    @Test
    void testUploadHl7Message_Valid() throws Exception {
        // Mock the service response
        Mockito.doNothing().when(messageProcessor).process(Mockito.anyString());

        mockMvc.perform(post("/v1/message")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("MSH|^~\\&|SendingApp|SendingFacility|ReceivingApp|ReceivingFacility|202304201230||ACK|1234|P|2.5")
                )
                .andExpect(status().isCreated()) // Expect 201 Created
                .andExpect(content().string("HL7 message uploaded successfully."));
    }

    // Test: Upload invalid HL7 message
    @Test
    void testUploadHl7Message_Invalid() throws Exception {
        // Mock the service to throw validation error
        Mockito.doThrow(new IllegalArgumentException("Invalid HL7 message format"))
                .when(messageProcessor).process(Mockito.anyString());

        mockMvc.perform(post("/v1/message")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Invalid HL7 message format"))
                .andExpect(status().isBadRequest()) // Expect 400 Bad Request
                .andExpect(content().string("Invalid HL7 message provided."));
    }

    // Test: Upload with missing or unsupported content type
    @Test
    void testUploadInvalidContentType() throws Exception {
        mockMvc.perform(post("/v1/message")
                        .contentType(MediaType.APPLICATION_JSON) // Unsupported content type
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType()); // Expect 415 Unsupported Media Type
    }

    // Test: Handle unexpected errors in service
    @Test
    void testServerError() throws Exception {
        // Mock the service to throw unexpected internal error
        Mockito.doThrow(new RuntimeException("Unexpected server error"))
                .when(messageProcessor).process(Mockito.any(Bundle.class));

        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content(TestUtils.getPatientJson()))
                .andExpect(status().isInternalServerError()) // Expect 500 Internal Server Error
                .andExpect(content().string("Internal Server Error."));
    }

    @Test
    void testUnsupportedHttpMethod() throws Exception {
        mockMvc.perform(get("/v1/message")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void testUploadFhirBundle_NullPayload() throws Exception {
        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUploadFhirBundle_ParsingException() throws Exception {
        // Simulate MedSynthException thrown by the FhirContext parser
        Mockito.doThrow(new MedSynthException("Parsing error"))
                .when(messageProcessor).process(Mockito.any(Bundle.class));

        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content("{\"resourceType\": \"Bundle\"}")) // Simulate invalid FHIR JSON
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid FHIR bundle provided."));
    }

    @Test
    void testUploadMissingContentType() throws Exception {
        mockMvc.perform(post("/v1/message")
                        .content("{ \"resourceType\": \"Bundle\" }"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void testUploadHl7Message_Success() throws Exception {
        mockMvc.perform(post("/v1/message")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("MSH|^~\\&|ADT|...")) // Valid HL7 raw message string
                .andExpect(status().isCreated())
                .andExpect(content().string("HL7 message uploaded successfully."));
    }

    @Test
    void testServerErrorScenario() throws Exception {
        // Simulate service failure in MessageProcessor
        Mockito.doThrow(new RuntimeException("Unexpected error"))
                .when(messageProcessor).process(Mockito.any(Bundle.class));

        mockMvc.perform(post("/v1/message")
                        .contentType("application/fhir+json")
                        .content(TestUtils.getPatientJson()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Internal Server Error."));
    }
}