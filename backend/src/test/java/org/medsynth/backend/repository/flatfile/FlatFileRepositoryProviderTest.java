package org.medsynth.backend.repository.flatfile;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

@SpringBootTest
class FlatFileRepositoryProviderTest {

    @Test
    @SuppressWarnings("unchecked")
    void getRepository_shouldThrowUnsupportedOperationExceptionForAnyType() {
        // Arrange
        FlatFileRepositoryProvider repositoryProvider = new FlatFileRepositoryProvider();
        Class<DataObject> mockType = (Class<DataObject>) mock(DataObject.class).getClass();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> repositoryProvider.getRepository(mockType),
                "Expected getRepository to throw UnsupportedOperationException for any type"
        );
    }
}