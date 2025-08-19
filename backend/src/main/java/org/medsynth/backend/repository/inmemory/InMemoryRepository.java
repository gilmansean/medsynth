package org.medsynth.backend.repository.inmemory;

import org.medsynth.backend.repository.DataObject;
import org.medsynth.backend.repository.DataRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * An in-memory implementation of the {@link DataRepository} interface.
 * This repository stores data objects in a thread-safe {@link ConcurrentHashMap},
 * allowing for quick access and modifications without the need for a physical database.
 *
 * @param <T> the type of data object that the repository manages. It must extend {@link DataObject}.
 *            <p>
 *            Key Features:
 *            - Thread-safe operations on data.
 *            - Provides methods to retrieve, store, delete, and check the existence of entities.
 *            - All operations are performed in-memory, making it suitable for lightweight and
 *            non-persistent data storage use cases.
 */
public class InMemoryRepository<T extends DataObject> implements DataRepository<T> {

    private final Map<String, T> store = new ConcurrentHashMap<>();

    @Override
    public T findById(String id) {
        return store.get(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void save(String id, T entity) {
        store.put(id, entity);
    }

    @Override
    public void deleteById(String id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(String id) {
        return store.containsKey(id);
    }
}