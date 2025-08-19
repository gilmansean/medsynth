package org.medsynth.backend.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paginated response for the list of patients")
public record PatientsResponseDto(@ArraySchema(
        schema = @Schema(description = "Array of patients"),
        arraySchema = @Schema(implementation = PatientDto.class)
) List<PatientDto> patients,
                                  @Schema(description = "Total number of patients available", example = "100") int totalCount,
                                  @Schema(description = "Current page number", example = "1") int page,
                                  @Schema(description = "Number of patients per page", example = "10") int pageSize) {

}