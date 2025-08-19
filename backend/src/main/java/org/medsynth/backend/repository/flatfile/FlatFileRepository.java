package org.medsynth.backend.repository.flatfile;

import org.medsynth.backend.repository.DataObject;
import org.medsynth.backend.repository.DataRepository;

import java.util.List;

/*
Placeholder, will fill out at a later time
 */
public class FlatFileRepository<T extends DataObject> implements DataRepository<T> {
    @Override
    public T findById(String id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public List<T> findAll() {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void save(String id, T entity) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void deleteById(String id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public boolean existsById(String id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
