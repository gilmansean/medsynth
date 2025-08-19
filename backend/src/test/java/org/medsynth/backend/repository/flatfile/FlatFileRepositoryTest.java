package org.medsynth.backend.repository.flatfile;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FlatFileRepositoryTest {

    @Test
    void testFindByIdThrowsUnsupportedOperationException() {
        // Arrange
        FlatFileRepository<DataObject> repository = new FlatFileRepository<>();
        String id = "123";

        // Act & Assert
        boolean expectedExceptionThrown = false;
        try {
            repository.findById(id);
        } catch (UnsupportedOperationException e) {
            expectedExceptionThrown = true;
        }
        assertTrue(expectedExceptionThrown, "Expected UnsupportedOperationException");
    }

    @Test
    void testFindAllThrowsUnsupportedOperationException() {
        // Arrange
        FlatFileRepository<DataObject> repository = new FlatFileRepository<>();

        // Act & Assert
        boolean expectedExceptionThrown = false;
        try {
            repository.findAll();
        } catch (UnsupportedOperationException e) {
            expectedExceptionThrown = true;
        }
        assertTrue(expectedExceptionThrown, "Expected UnsupportedOperationException");
    }

    @Test
    void testSaveThrowsUnsupportedOperationException() {
        // Arrange
        FlatFileRepository<DataObject> repository = new FlatFileRepository<>();
        String id = "123";
        DataObject entity = new DataObject(); // Create a valid instance of DataObject if needed

        // Act & Assert
        boolean expectedExceptionThrown = false;
        try {
            repository.save(id, entity);
        } catch (UnsupportedOperationException e) {
            expectedExceptionThrown = true;
        }
        assertTrue(expectedExceptionThrown, "Expected UnsupportedOperationException");
    }

    @Test
    void testDeleteByIdThrowsUnsupportedOperationException() {
        // Arrange
        FlatFileRepository<DataObject> repository = new FlatFileRepository<>();
        String id = "123";

        // Act & Assert
        boolean expectedExceptionThrown = false;
        try {
            repository.deleteById(id);
        } catch (UnsupportedOperationException e) {
            expectedExceptionThrown = true;
        }
        assertTrue(expectedExceptionThrown, "Expected UnsupportedOperationException");
    }

    @Test
    void testExistsByIdThrowsUnsupportedOperationException() {
        // Arrange
        FlatFileRepository<DataObject> repository = new FlatFileRepository<>();
        String id = "123";

        // Act & Assert
        boolean expectedExceptionThrown = false;
        try {
            repository.existsById(id);
        } catch (UnsupportedOperationException e) {
            expectedExceptionThrown = true;
        }
        assertTrue(expectedExceptionThrown, "Expected UnsupportedOperationException");
    }
}