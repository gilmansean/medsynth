package org.medsynth.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.medsynth.backend.repository.DataObject;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Observation extends DataObject {
    private String id;
    private String subject;
    private String code;

    public static Observation fromFhir(org.hl7.fhir.r4.model.Observation observation) {
        if (observation == null) {
            return null;
        }
        Observation obs = new Observation();
        obs.setId(observation.getId());
        obs.setSubject(observation.getSubject().getReference());
        obs.setCode(observation.getCode().getCodingFirstRep().getCode());
        return obs;
    }

    public static org.hl7.fhir.r4.model.Observation toFhirObservation(Observation origionalObservation) {
        if (origionalObservation == null) {
            return null;
        }
        org.hl7.fhir.r4.model.Observation observation = new org.hl7.fhir.r4.model.Observation();
        observation.setId(origionalObservation.getId());
        observation.setSubject(new org.hl7.fhir.r4.model.Reference(origionalObservation.getSubject()));
        observation.setCode(new org.hl7.fhir.r4.model.CodeableConcept().addCoding(new org.hl7.fhir.r4.model.Coding().setCode(origionalObservation.getCode())));
        return observation;
    }
}