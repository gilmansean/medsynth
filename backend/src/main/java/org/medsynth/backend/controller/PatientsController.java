package org.medsynth.backend.controller;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.PatientDto;
import org.medsynth.backend.dto.PatientQuery;
import org.medsynth.backend.dto.PatientsResponseDto;
import org.medsynth.backend.exception.InvalidRequestException;
import org.medsynth.backend.exception.MedSynthException;
import org.medsynth.backend.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsible for managing patient-related operations for version 1 of the API.
 * Provides endpoints to list patients, retrieve details of a specific patient, update patient
 * information, and delete patient records.
 */
@RestController
@RequestMapping("/v1/patients")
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
            @RequestParam(required = false) Integer ageMax,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender
    ) {
        return ResponseEntity.ok(patientService.searchPatients(
                new PatientQuery(page, pageSize, ageMin, ageMax, name, gender)
        ));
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
        return ResponseEntity.ok(patientService.requirePatient(patientId).toDto());
    }

    /**
     * Handles the creation of a new patient. This method consumes a JSON payload
     * containing patient details and saves the new patient if the data is valid.
     * Appropriate HTTP status codes are returned based on the outcome.
     *
     * @param patientDto validated patient details
     * @return a ResponseEntity containing the created patient
     * @throws MedSynthException if the patient violates a domain rule
     */
    @PostMapping(consumes = "application/json")
    @Timed(value = "medsynth.patients.create.timed", description = "Time taken to create a new patient")
    @Counted(value = "medsynth.patients.create.count", description = "Number of times patient create endpoint was called")
    public ResponseEntity<PatientDto> createPatient(
            @Valid @RequestBody PatientDto patientDto
    ) throws MedSynthException {
        Patient created = patientService.savePatient(Patient.fromDto(patientDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toDto());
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
    public ResponseEntity<PatientDto> updatePatient(
            @PathVariable("patient-id") String patientId,
            @Valid @RequestBody PatientDto patientDto
    ) throws MedSynthException {
        if (patientId.isBlank()
                || patientDto.id() == null
                || !patientDto.id().equals(patientId)) {
            throw new InvalidRequestException("Path patient ID must match the request body ID.");
        }
        patientService.requirePatient(patientId);
        patientService.updatePatient(Patient.fromDto(patientDto));
        return ResponseEntity.ok(patientService.requirePatient(patientId).toDto());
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
        if (patientId.isBlank()) {
            throw new InvalidRequestException("Patient ID must not be blank.");
        }
        patientService.requirePatient(patientId);
        patientService.deletePatient(patientId);
        return ResponseEntity.noContent().build();
    }
}
