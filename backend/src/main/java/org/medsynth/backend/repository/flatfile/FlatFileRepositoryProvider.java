package org.medsynth.backend.repository.flatfile;

import lombok.extern.slf4j.Slf4j;
import org.medsynth.backend.repository.DataObject;
import org.medsynth.backend.repository.DataRepository;
import org.medsynth.backend.repository.RepositoryProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "medsynth.repository.type", havingValue = "flatfile", matchIfMissing = false)
@Slf4j
public class FlatFileRepositoryProvider implements RepositoryProvider {
    @Override
    public <T extends DataObject> DataRepository<T> getRepository(Class<T> type) {
        log.debug("Getting repository for {}", type.getName());
        log.error("Not yet implemented");
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
