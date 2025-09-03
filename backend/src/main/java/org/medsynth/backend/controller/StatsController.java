package org.medsynth.backend.controller;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.domain.Patient;
import org.medsynth.backend.dto.StatsSummaryDto;
import org.medsynth.backend.service.PatientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for retrieving statistical information related to patients.
 * Provides endpoints for gathering insights such as total patient count,
 * average age, and gender distribution.
 */
@RestController
@RequestMapping("/v1/stats")
@Slf4j
public class StatsController {

    private final PatientService patientService;

    public StatsController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Get statistics summary endpoint.
     */
    @Operation(
            summary = "Get summary statistics",
            description = "Retrieve a summary of statistics about the patients, including total count, average age, and gender distribution.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful response with summary statistics",
                            content = @Content(schema = @Schema(implementation = StatsSummaryDto.class))
                    ),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/summary")
    @Timed(value = "medsynth.stats.summary.timed", description = "Time taken to get stats summary")
    @Counted(value = "medsynth.stats.summary.count", description = "Number of times stats summary endpoint was called")
    public StatsSummaryDto getStatsSummary() {
        List<Patient> patients = patientService.listPatients();
        int totalCount = patients.size();
        double averageAge = patients.stream()
                .mapToInt(Patient::getAge)
                .average()
                .orElse(0.0);

        //TODO: create a stats service to calculate some real stats.  Then we can expand out the tests for this
        Map<String, Long> genderDistribution = patients.stream()
                .map(Patient::toDto)
                .collect(Collectors.groupingBy(org.medsynth.backend.dto.PatientDto::gender, Collectors.counting()));

        // Construct and return summary DTO
        return new StatsSummaryDto(totalCount, averageAge, genderDistribution);
    }
}