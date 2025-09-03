package org.medsynth.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.exception.MedSynthException;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientsController.class)
public class PatientsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @BeforeEach
    void setUp() {
        // Mock data
        List<Patient> patients = List.of(
                new Patient("1", "John", "Doe", 25, "male"),
                new Patient("2", "Jane", "Smith", 30, "female"),
                new Patient("3", "Alice", "Brown", 40, "female"),
                new Patient("4", "Bob", "Johnson", 35, "male")
        );

        // Configure mock behavior
        Mockito.when(patientService.listPatients()).thenReturn(patients);
        Mockito.when(patientService.getPatient("1")).thenReturn(new Patient("1", "John", "Doe", 25, "male"));
        Mockito.when(patientService.getPatient("999")).thenReturn(null);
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
        Mockito.when(patientService.listPatients()).thenReturn(List.of());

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
        Mockito.doThrow(new MedSynthException("Can not update a non existent patient. Use save() method instead"))
                .when(patientService).updatePatient(Mockito.any(Patient.class));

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
                .andExpect(status().is2xxSuccessful());
    }

}