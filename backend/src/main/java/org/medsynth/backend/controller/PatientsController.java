package org.medsynth.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.dto.PatientsResponseDto;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.service.PatientService;
import org.medsynth.backend.servlet.http.CachedBodyHttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller responsible for managing patient-related operations for version 1 of the API.
 * Provides endpoints to list patients, retrieve details of a specific patient, update patient
 * information, and delete patient records.
 */
@RestController
@RequestMapping("/v1/patients")
@Slf4j
public class PatientsController {

    private final PatientService patientService;

    public PatientsController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * List Patients endpoint.
     */
    @Operation(
            summary = "List patients",
            description = "Retrieve a paginated list of patients with optional age and gender filters.",
            parameters = {
                    @Parameter(name = "page", description = "Page number for pagination", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
                    @Parameter(name = "pageSize", description = "Number of patients per page", example = "10", schema = @Schema(type = "integer", defaultValue = "10")),
                    @Parameter(name = "ageMin", description = "Minimum patient age filter", example = "18", schema = @Schema(type = "integer")),
                    @Parameter(name = "gender", description = "Gender filter (e.g., male or female)", example = "female", schema = @Schema(type = "string"))
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful response with a paginated list of patients",
                            content = @Content(schema = @Schema(implementation = PatientsResponseDto.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid query parameters"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping
    @Timed(value = "medsynth.patients.list.timed", description = "Time taken to get patients list")
    @Counted(value = "medsynth.patients.list.count", description = "Number of times patients list endpoint was called")
    public ResponseEntity<PatientsResponseDto> listPatients(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer ageMin,
            @RequestParam(required = false) String gender
    ) {
        List<PatientDto> filteredPatients = patientService.listPatients().stream()
                .filter(patient -> (ageMin == null || patient.getAge() >= ageMin))
                .filter(patient -> (gender == null || patient.getGender().equalsIgnoreCase(gender)))
                .map(Patient::toDto)
                .collect(Collectors.toList());

        int totalCount = filteredPatients.size();
        if (totalCount < 1) {
            return ResponseEntity.ok(new PatientsResponseDto(List.of(), totalCount, page, pageSize));
        }
        int fromIndex = Math.min((page - 1) * pageSize, totalCount);
        int toIndex = Math.min(fromIndex + pageSize, totalCount);
        if (fromIndex < 0
                || toIndex < 0
                || fromIndex >= totalCount
                || toIndex >= totalCount) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        List<PatientDto> paginatedPatients = filteredPatients.subList(fromIndex, toIndex);

        return ResponseEntity.ok(new PatientsResponseDto(paginatedPatients, totalCount, page, pageSize));
    }

    /**
     * Get Patient Details by ID endpoint.
     */
    @Operation(
            summary = "Get patient details",
            description = "Retrieve details of a specific patient by their unique ID.",
            parameters = {
                    @Parameter(name = "patient-id", description = "Unique identifier of the patient", required = true, schema = @Schema(type = "string"))
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful response with the requested patient details",
                            content = @Content(schema = @Schema(implementation = PatientDto.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Patient not found"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/{patient-id}")
    @Timed(value = "medsynth.patients.get.timed", description = "Time taken to get patient details")
    @Counted(value = "medsynth.patients.get.count", description = "Number of times patient details endpoint was called")
    public ResponseEntity<PatientDto> getPatientById(
            @PathVariable("patient-id") String patientId
    ) {
        Patient patient = patientService.getPatient(patientId);

        if (patient != null) {
            return ResponseEntity.ok(patient.toDto());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    /**
     * Update Patient endpoint.
     */
    @Operation(
            summary = "Update patient details",
            description = "Update the details of an existing patient by their unique identifier.",
            parameters = {
                    @Parameter(name = "patient-id", description = "Unique identifier of the patient to be updated", required = true, schema = @Schema(type = "string"))
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated patient information to save",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PatientDto.class))
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully updated the patient details",
                            content = @Content(schema = @Schema(implementation = PatientDto.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request body or parameters"),
                    @ApiResponse(responseCode = "404", description = "Patient not found"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PutMapping(value = "/{patient-id}", consumes = "application/json")
    @Timed(value = "medsynth.patients.update.timed", description = "Time taken to update patient details")
    @Counted(value = "medsynth.patients.update.count", description = "Number of times patient details endpoint was called")
    public ResponseEntity<PatientDto> updatePatient(@PathVariable("patient-id") String patientId, HttpServletRequest request) throws JsonProcessingException {
        // Read the raw request InputStream
        CachedBodyHttpServletRequest cachedRequest = (CachedBodyHttpServletRequest) request.getAttribute("cachedBodyRequest");
        if (cachedRequest == null) {
            log.error("Request body could not be read.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        // Parse the JSON body into a Bundle
        String jsonBody = cachedRequest.getCachedBody();
        PatientDto patientDto = new ObjectMapper().readValue(jsonBody, PatientDto.class);

        if (patientId == null
                || patientId.isBlank()
                || patientDto == null
                || patientDto.id() == null
                || !patientDto.id().equals(patientId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        try {
            patientService.updatePatient(Patient.fromDto(patientDto));
        } catch (MedSynthException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(patientService.getPatient(patientId).toDto());
    }

    /**
     * Delete Patient endpoint.
     */
    @Operation(
            summary = "Delete patient record",
            description = "Delete a patient record by their unique identifier.",
            parameters = {
                    @Parameter(name = "patient-id", description = "Unique identifier of the patient to be deleted", required = true, schema = @Schema(type = "string"))
            },
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Successfully deleted the patient record"
                    ),
                    @ApiResponse(responseCode = "404", description = "Patient not found"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @DeleteMapping("/{patient-id}")
    @Timed(value = "medsynth.patients.delete.timed", description = "Time taken to delete patient record")
    @Counted(value = "medsynth.patients.delete.count", description = "Number of times patient delete endpoint was called")
    public ResponseEntity<Void> deletePatient(@PathVariable("patient-id") String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        patientService.deletePatient(patientId);
        return ResponseEntity.noContent().build();
    }

}