package org.medsynth.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.service.PatientService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatsController.class)
public class StatsControllerTest {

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
    }

    @Test
    void testGetStatsSummary() throws Exception {
        mockMvc.perform(get("/v1/stats/summary")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount", is(4)))
                .andExpect(jsonPath("$.averageAge", is(closeTo(32.5, 0.1))))
                .andExpect(jsonPath("$.genderDistribution.male", is(2)))
                .andExpect(jsonPath("$.genderDistribution.female", is(2)));
    }
}