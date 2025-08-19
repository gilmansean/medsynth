package org.medsynth.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "Patient details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatientDto {
    @Schema(description = "Unique identifier of the patient", example = "1")
    @JsonProperty("id")
    private String id;

    @Schema(description = "First name of the patient", example = "John")
    @JsonProperty("firstName")
    private String firstName;

    @Schema(description = "Last name of the patient", example = "Doe")
    @JsonProperty("lastName")
    private String lastName;

    @Schema(description = "Age of the patient", example = "25")
    @JsonProperty("age")
    private Integer age;

    @Schema(description = "Gender of the patient (e.g., male or female)", example = "male")
    @JsonProperty("gender")
    private String gender;
}
