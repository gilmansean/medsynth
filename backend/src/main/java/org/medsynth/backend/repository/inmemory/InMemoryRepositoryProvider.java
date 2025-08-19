package org.medsynth.backend.repository.inmemory;

import org.medsynth.backend.repository.DataObject;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides an in-memory implementation of the {@link RepositoryProvider} interface.
 * This implementation serves as a factory for obtaining instances of {@link DataRepository},
 * each of which manages a specific type of {@link DataObject}. Repositories are initialized
 * in-memory and stored in a thread-safe {@link ConcurrentHashMap}.
 * <p>
 * The class is annotated with {@code @Repository} to mark it as a Spring repository bean.
 * It also uses the {@code @ConditionalOnProperty} annotation to activate this implementation
 * when the configuration property "medsynth.repository.type" is set to "inmemory" or absent.
 * <p>
 * Key Details:
 * - Each repository instance is created on demand for a specific data object type
 * and stored in the internal registry to ensure reusability.
 * - The internal registry uses a {@link ConcurrentHashMap} to ensure thread-safety in
 * concurrent access scenarios.
 * - Designed for use cases that require lightweight and non-persistent data storage.
 * <p>
 * Annotations:
 * - {@code @Repository}: Marks this class as a Spring-managed repository bean.
 * - {@code @ConditionalOnProperty}: Configures activation based on a specific property value.
 * <p>
 * Thread Safety:
 * This class is thread-safe. All repositories are stored in a thread-safe map,
 * ensuring concurrent access does not lead to inconsistent behavior.
 */
@Repository
@ConditionalOnProperty(name = "medsynth.repository.type", havingValue = "inmemory", matchIfMissing = true)
public class InMemoryRepositoryProvider implements RepositoryProvider {

    private final Map<Class<?>, DataRepository<?>> registry = new ConcurrentHashMap<>();

    /**
     * Retrieves the in-memory repository instance for the specified type of {@link DataObject}.
     * If a repository for the given type does not already exist, it is created and stored in the registry.
     *
     * @param <T>  the specific type of {@link DataObject} for which the repository is requested
     * @param type the {@link Class} object representing the type of {@link DataObject}
     * @return a {@link DataRepository} instance managing instances of the specified type
     */
    @SuppressWarnings("unchecked")
    public <T extends DataObject> DataRepository<T> getRepository(Class<T> type) {
        return (DataRepository<T>) registry.computeIfAbsent(
                type,
                k -> new InMemoryRepository<>()
        );
    }
}