package org.medsynth.backend.repository;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a generic data object with a single identifier property.
 * This class serves as a base class for domain objects that require a unique
 * identifier. It is intended to be extended by other domain-specific classes.
 * <p>
 * Features:
 * - Provides a standardized structure for classes with an identifier.
 * - Includes convenient annotation-based getter, setter, no-argument constructor,
 * and all-arguments constructor methods via Lombok annotations.
 * <p>
 * Usage:
 * This class is primarily designed to be extended by domain-specific entities
 * or used as a generic type in repositories or utility classes.
 * <p>
 * An example usage of this class is as a base class for objects stored in
 * repositories or converted to and from external systems like FHIR.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DataObject {
    private String id;

}
