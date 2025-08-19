package org.medsynth.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Summary of statistics about the patients")
public record StatsSummaryDto(@Schema(description = "Total number of patients", example = "100") int totalCount,
                              @Schema(description = "Average age of the patients", example = "30.5") double averageAge,
                              @Schema(description = "Distribution of patients by gender", example = "{\"male\": 50, \"female\": 50}") Map<String, Long> genderDistribution) {

}