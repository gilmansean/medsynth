package org.medsynth.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.dto.PatientQuery;
import org.medsynth.backend.dto.PatientsResponseDto;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.exception.ResourceNotFoundException;
import org.medsynth.backend.repository.inmemory.InMemoryRepositoryProvider;
import org.medsynth.backend.service.PatientService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientsController.class)
public class PatientsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @BeforeEach
    void setUp() throws MedSynthException {
        // Mock data
        List<Patient> patients = List.of(
                new Patient("1", "John", "Doe", 25, "male"),
                new Patient("2", "Jane", "Smith", 30, "female"),
                new Patient("3", "Alice", "Brown", 40, "female"),
                new Patient("4", "Bob", "Johnson", 35, "male")
        );

        // Configure mock behavior
        PatientService searchService = new PatientService(new InMemoryRepositoryProvider());
        for (Patient patient : patients) {
            searchService.savePatient(patient);
        }
        Mockito.when(patientService.searchPatients(Mockito.any(PatientQuery.class)))
                .thenAnswer(invocation -> searchService.searchPatients(invocation.getArgument(0)));
        Mockito.when(patientService.requirePatient("1"))
                .thenReturn(new Patient("1", "John", "Doe", 25, "male"));
        Mockito.when(patientService.requirePatient("123"))
                .thenReturn(new Patient("123", "Delete", "Me", 40, "unknown"));
        Mockito.when(patientService.requirePatient("999"))
                .thenThrow(new ResourceNotFoundException("Patient '999' was not found."));
        Mockito.doNothing().when(patientService).deletePatient("123");
    }

    // Test: List patients with pagination
    @Test
    void testListPatients() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("page", "1")
                        .param("pageSize", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients", hasSize(2))) // Check for 2 patients due to pagination
                .andExpect(jsonPath("$.totalCount", is(4)))    // Total patients count
                .andExpect(jsonPath("$.page", is(1)))          // Current page
                .andExpect(jsonPath("$.pageSize", is(2)));     // Patients per page
    }

    @Test
    void testListPatients_LastPageIncludesFinalPatient() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("page", "2")
                        .param("pageSize", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients", hasSize(1)))
                .andExpect(jsonPath("$.patients[0].id", is("4")));
    }

    @Test
    void testListPatients_SinglePatientResult() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("name", "Alice Brown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients", hasSize(1)))
                .andExpect(jsonPath("$.patients[0].id", is("3")));
    }

    @Test
    void testListPatients_AgeRangeAndGenderFilters() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("ageMin", "30")
                        .param("ageMax", "35")
                        .param("gender", "female"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients", hasSize(1)))
                .andExpect(jsonPath("$.patients[0].id", is("2")));
    }

    @Test
    void testListPatients_InvalidAgeRange() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("ageMin", "40")
                        .param("ageMax", "20"))
                .andExpect(status().isBadRequest());
    }

    // Test: Retrieve patient by valid ID
    @Test
    void testGetPatientById_ValidId() throws Exception {
        mockMvc.perform(get("/v1/patients/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("1")))
                .andExpect(jsonPath("$.firstName", is("John")))
                .andExpect(jsonPath("$.lastName", is("Doe")))
                .andExpect(jsonPath("$.age", is(25)))
                .andExpect(jsonPath("$.gender", is("male")));
    }

    // Test: Invalid patient ID
    @Test
    void testGetPatientById_InvalidId() throws Exception {
        mockMvc.perform(get("/v1/patients/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Expect 404 for non-existent ID
    }

    // Additional Test: List patients with empty result
    @Test
    void testListPatients_Empty() throws Exception {
        Mockito.when(patientService.searchPatients(Mockito.any(PatientQuery.class)))
                .thenReturn(new PatientsResponseDto(List.of(), 0, 1, 2));

        mockMvc.perform(get("/v1/patients")
                        .param("page", "1")
                        .param("pageSize", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients", hasSize(0))) // Verify empty patients list
                .andExpect(jsonPath("$.totalCount", is(0)));   // Total count is zero
    }

    // Additional Test: Invalid page number for pagination
    @Test
    void testListPatients_InvalidPageNumber() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("page", "-1") // Invalid negative page number
                        .param("pageSize", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()); // Expect 400 Bad Request
    }

    // Additional Test: Excessively large page size
    @Test
    void testListPatients_PageSizeTooLarge() throws Exception {
        mockMvc.perform(get("/v1/patients")
                        .param("page", "1")
                        .param("pageSize", "1000") // Excessively large page size
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()); // Expect 400 Bad Request
    }

    @Test
    void testCreatePatient_Success() throws Exception {
        // Arrange
        String newId = "42";
        PatientDto payload = new PatientDto(newId, "Ada", "Lovelace", 36, "female");

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(payload);

        // Mock service: save succeeds, and get returns created entity
        Mockito.when(patientService.savePatient(Mockito.any(Patient.class)))
                .thenReturn(new Patient(newId, "Ada", "Lovelace", 36, "female"));

        // Act & Assert
        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(newId)))
                .andExpect(jsonPath("$.firstName", is("Ada")))
                .andExpect(jsonPath("$.lastName", is("Lovelace")))
                .andExpect(jsonPath("$.age", is(36)))
                .andExpect(jsonPath("$.gender", is("female")));
    }

    @Test
    void testCreatePatient_DuplicateId_BadRequest() throws Exception {
        // Arrange: service throws on duplicate/invalid state
        String newId = "1"; // already exists in setup mock data
        PatientDto payload = new PatientDto(newId, "John", "Doe", 25, "male");

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(payload);

        Mockito.doThrow(new MedSynthException("Duplicate ID detected"))
                .when(patientService).savePatient(Mockito.any(Patient.class));

        // Act & Assert
        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreatePatient_MissingId_GeneratesId() throws Exception {
        String generatedId = "generated-id";
        String json = """
                {
                  "id": "",
                  "firstName": "NoId",
                  "lastName": "User",
                  "age": 20,
                  "gender": "unknown"
                }
                """;
        Mockito.when(patientService.savePatient(Mockito.any(Patient.class)))
                .thenReturn(new Patient(generatedId, "NoId", "User", 20, "unknown"));

        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(generatedId)));
    }

    @Test
    void testCreatePatient_InvalidJson_BadRequest() throws Exception {
        // Arrange: malformed JSON payload
        String badJson = "{ \"id\": \"abc\", \"firstName\": \"Bad\" "; // missing closing braces, etc.

        // Act & Assert
        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreatePatient_InvalidFields_ReturnsProblemDetails() throws Exception {
        String json = """
                {
                  "firstName": "",
                  "lastName": "Patient",
                  "age": -1,
                  "gender": "invalid"
                }
                """;

        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation failed")))
                .andExpect(jsonPath("$.errors.firstName", is("must not be blank")));
    }

    @Test
    void testUpdatePatient_Success() throws Exception {
        // Arrange: Mock updatePatient method and input
        String patientId = "1";
        PatientDto updatedPatient = new PatientDto(patientId, "John", "Doe", 25, "male");

        ObjectMapper objectMapper = new ObjectMapper();
        String patientRequestJson = objectMapper.writeValueAsString(updatedPatient);

        // Act & Assert
        mockMvc.perform(put("/v1/patients/{patient-id}", patientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patientRequestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is(updatedPatient.firstName())))
                .andExpect(jsonPath("$.lastName", is(updatedPatient.lastName())))
                .andExpect(jsonPath("$.age", is(updatedPatient.age())))
                .andExpect(jsonPath("$.gender", is(updatedPatient.gender())));
    }

    @Test
    void testUpdatePatient_NotFound() throws Exception {
        // Arrange: Patient ID not found
        String patientId = "999";
        PatientDto updatedPatient = new PatientDto(patientId, "John", "Doe", 31, "male");

        ObjectMapper objectMapper = new ObjectMapper();
        String patientRequestJson = objectMapper.writeValueAsString(updatedPatient);
        // Act & Assert
        mockMvc.perform(put("/v1/patients/{patient-id}", patientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patientRequestJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeletePatient_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/v1/patients/{patient-id}", "123"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeletePatient_NotFound() throws Exception {
        // Arrange: Patient ID not found
        String patientId = "999";

        // Act & Assert
        mockMvc.perform(delete("/v1/patients/{patient-id}", patientId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testListPatients_PageTooFar_BadRequest() throws Exception {
        // With totalCount=4 and pageSize=2, page=3 makes fromIndex=4, which triggers BAD_REQUEST
        mockMvc.perform(get("/v1/patients")
                        .param("page", "3")
                        .param("pageSize", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreatePatient_EmptyBody_BadRequest() throws Exception {
        // No content should lead to parse failure -> 400
        mockMvc.perform(post("/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdatePatient_BadRequest_MismatchedId() throws Exception {
        String pathId = "1";
        // Body has different id -> 400
        PatientDto payload = new PatientDto("DIFFERENT", "John", "Doe", 25, "male");
        String json = new ObjectMapper().writeValueAsString(payload);

        mockMvc.perform(put("/v1/patients/{patient-id}", pathId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdatePatient_EmptyBody_BadRequest() throws Exception {
        // No content should lead to parse failure -> 400
        mockMvc.perform(put("/v1/patients/{patient-id}", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDeletePatient_BlankId_BadRequest() throws Exception {
        mockMvc.perform(delete("/v1/patients/ "))
                .andExpect(status().isBadRequest());
    }

}
