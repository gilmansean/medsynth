package org.medsynth.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Patient details")
public record PatientDto(@Schema(description = "Unique identifier of the patient", example = "1") String id,
                         @Schema(description = "First name of the patient", example = "John") String firstName,
                         @Schema(description = "Last name of the patient", example = "Doe") String lastName,
                         @Schema(description = "Age of the patient", example = "25") Integer age,
                         @Schema(description = "Gender of the patient (e.g., male or female)", example = "male") String gender) {

}