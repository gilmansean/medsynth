package org.medsynth.backend.repository;

/**
 * Defines a provider interface for accessing repository instances for specific types of {@link DataObject}.
 * Implementations of this interface act as factories for {@link DataRepository} objects, enabling
 * type-safe, centralized repository management.
 * <p>
 * Key Features:
 * - Supports dynamic retrieval or creation of repository instances based on the provided {@link Class} type.
 * - Ensures that repository instances are specific to the type of {@link DataObject} they manage.
 * - Promotes consistency and reusability across multiple repository implementations.
 * <p>
 * Method:
 * - The `getRepository` method accepts the {@link Class} type of the {@link DataObject} subtype
 * and returns a corresponding {@link DataRepository} instance.
 * <p>
 * Use Cases:
 * - Enables dependency injection and decoupled design by separating the repository creation logic
 * from the services that use the repositories.
 * - Provides an abstraction for utilizing repositories across environments, such as in-memory,
 * database, or file system-based implementations.
 */
public interface RepositoryProvider {
    /**
     * Retrieves the {@link DataRepository} instance that corresponds to the specified
     * {@link DataObject} subtype.
     *
     * @param <T>  the type of {@link DataObject} that the repository manages
     * @param type the {@link Class} object representing the type of {@link DataObject}
     *             for which the repository is requested
     * @return the {@link DataRepository} instance responsible for managing data objects
     * of the specified type
     */
    <T extends DataObject> DataRepository<T> getRepository(Class<T> type);
}
