package org.medsynth.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Patient details")
@JsonIgnoreProperties(ignoreUnknown = true)
public record PatientDto(@Schema(description = "Unique identifier of the patient", example = "1") String id,
                         @NotBlank @Size(max = 100)
                         @Schema(description = "First name of the patient", example = "John") String firstName,
                         @NotBlank @Size(max = 100)
                         @Schema(description = "Last name of the patient", example = "Doe") String lastName,
                         @NotNull @Min(0) @Max(130)
                         @Schema(description = "Age of the patient", example = "25") Integer age,
                         @NotBlank
                         @Pattern(regexp = "(?i)male|female|other|unknown")
                         @Schema(description = "FHIR administrative gender", example = "male") String gender) {

}
