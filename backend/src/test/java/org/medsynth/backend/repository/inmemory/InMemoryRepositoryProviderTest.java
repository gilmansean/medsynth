package org.medsynth.backend.repository.inmemory;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;
import org.medsynth.backend.repository.DataRepository;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
class InMemoryRepositoryProviderTest {

    /**
     * This class tests the functionality of the `getRepository` method
     * in `InMemoryRepositoryProvider`, which provides an in-memory repository
     * for a given type of `DataObject`. It ensures that repositories are properly
     * created, cached, and returned for the requested type.
     */

    @Test
    void getRepository_ShouldReturnRepositoryForType_WhenTypeIsRequested() {
        // Arrange
        InMemoryRepositoryProvider repositoryProvider = new InMemoryRepositoryProvider();

        // Act
        DataRepository<SampleDataObject> repository = repositoryProvider.getRepository(SampleDataObject.class);

        // Assert
        assertNotNull(repository, "Repository should not be null");
    }

    @Test
    void getRepository_ShouldReturnSameRepository_ForSameType() {
        // Arrange
        InMemoryRepositoryProvider repositoryProvider = new InMemoryRepositoryProvider();

        // Act
        DataRepository<SampleDataObject> repository1 = repositoryProvider.getRepository(SampleDataObject.class);
        DataRepository<SampleDataObject> repository2 = repositoryProvider.getRepository(SampleDataObject.class);

        // Assert
        assertSame(repository1, repository2, "The same repository instance should be returned for the same type");
    }

    /**
     * A sample implementation of `DataObject` for testing purposes.
     */
    private static class SampleDataObject extends DataObject {

    }
}