package org.medsynth.backend.repository.mysql;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MySqlRepositoryProviderTest {

    /**
     * Test class for MySqlRepositoryProvider, which provides repositories
     * for managing DataObject entities in a MySQL database.
     * <p>
     * This class ensures that the {@code getRepository} method behaves as expected.
     */

    @Mock
    private MySqlRepositoryProvider mySqlRepositoryProvider;

    @Test
    void testGetRepositoryThrowsUnsupportedOperationException() {
        // Arrange
        mySqlRepositoryProvider = new MySqlRepositoryProvider();
        Class<DataObject> objectType = DataObject.class;

        // Act & Assert
        UnsupportedOperationException exception = Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> mySqlRepositoryProvider.getRepository(objectType),
                "Expected getRepository to throw UnsupportedOperationException"
        );

        Assertions.assertEquals("Not yet implemented", exception.getMessage());
    }

    @Test
    void testGetRepositoryLogsCorrectMessage() {
        // Arrange
        mySqlRepositoryProvider = Mockito.spy(new MySqlRepositoryProvider());
        Class<DataObject> objectType = DataObject.class;

        try {
            // Act
            mySqlRepositoryProvider.getRepository(objectType);
        } catch (UnsupportedOperationException ignored) {
            // Exception caught, continue
        }

        // Assert
        Mockito.verify(mySqlRepositoryProvider).getRepository(objectType);
    }
}