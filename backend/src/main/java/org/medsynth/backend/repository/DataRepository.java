package org.medsynth.backend.repository;

import java.util.List;

/**
 * Represents a generic repository interface for managing data objects of type {@link DataObject}.
 * This interface defines common operations for CRUD and entity existence checks, promoting
 * a consistent design for repositories across different implementations.
 *
 * @param <T> the type of data object that the repository manages. It must extend {@link DataObject}.
 *            <p>
 *            Methods:
 *            - findById: Retrieves a data object by its identifier.
 *            - findAll: Retrieves a list of all available data objects.
 *            - save: Stores or updates a data object by its identifier.
 *            - deleteById: Removes a data object by its identifier.
 *            - existsById: Checks if a data object exists by its identifier.
 */
public interface DataRepository<T extends DataObject> {
    /**
     * Retrieves a data object by its unique identifier.
     *
     * @param id the unique identifier of the data object to be retrieved
     * @return the data object associated with the given identifier, or null if no such object exists
     */
    T findById(String id);

    /**
     * Retrieves a list of all available data objects managed by the repository.
     *
     * @return a list containing all data objects of type T managed by the repository
     */
    List<T> findAll();

    /**
     * Saves or updates a given data object in the repository with the specified identifier.
     *
     * @param id     the unique identifier of the data object to be stored or updated
     * @param entity the data object to be saved in the repository
     */
    void save(String id, T entity);

    /**
     * Removes the data object associated with the specified identifier from the repository.
     *
     * @param id the unique identifier of the data object to be deleted
     */
    void deleteById(String id);

    /**
     * Checks whether a data object with the specified identifier exists in the repository.
     *
     * @param id the unique identifier of the data object to check for existence
     * @return true if a data object with the specified identifier exists, false otherwise
     */
    boolean existsById(String id);
}