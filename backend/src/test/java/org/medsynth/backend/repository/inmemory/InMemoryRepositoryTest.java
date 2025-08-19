package org.medsynth.backend.repository.inmemory;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    @Test
    void testFindById_whenObjectExists_shouldReturnObject() {
        // Arrange
        InMemoryRepository<DataObject> repository = new InMemoryRepository<>();
        String id = "test-id";
        DataObject dataObject = new DataObject();
        repository.save(id, dataObject);

        // Act
        DataObject result = repository.findById(id);

        // Assert
        assertNotNull(result);
        assertEquals(dataObject, result);
    }

    @Test
    void testFindById_whenObjectDoesNotExist_shouldReturnNull() {
        // Arrange
        InMemoryRepository<DataObject> repository = new InMemoryRepository<>();
        String id = "non-existent-id";

        // Act
        DataObject result = repository.findById(id);

        // Assert
        assertNull(result);
    }

    @Test
    void testFindById_whenRepositoryIsEmpty_shouldReturnNull() {
        // Arrange
        InMemoryRepository<DataObject> repository = new InMemoryRepository<>();

        // Act
        DataObject result = repository.findById("any-id");

        // Assert
        assertNull(result);
    }
}