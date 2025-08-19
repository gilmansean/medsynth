package org.medsynth.backend.repository.mysql;

import org.junit.jupiter.api.Test;
import org.medsynth.backend.repository.DataObject;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MySqlRepositoryTest {

    @Test
    void testFindByIdThrowsUnsupportedOperationException() {
        // Arrange
        MySqlRepository<DataObject> repository = new MySqlRepository<>();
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
        MySqlRepository<DataObject> repository = new MySqlRepository<>();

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
        MySqlRepository<DataObject> repository = new MySqlRepository<>();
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
        MySqlRepository<DataObject> repository = new MySqlRepository<>();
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
        MySqlRepository<DataObject> repository = new MySqlRepository<>();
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