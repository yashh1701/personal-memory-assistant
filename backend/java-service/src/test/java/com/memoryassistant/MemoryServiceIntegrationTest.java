package com.memoryassistant;

import com.memoryassistant.entity.Memory;
import com.memoryassistant.repository.MemoryRepository;
import com.memoryassistant.service.MemoryService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
public class MemoryServiceIntegrationTest {

    @Autowired
    private MemoryService memoryService;

    @Autowired
    private MemoryRepository memoryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldCreateAndRetrieveMemory() {
        // Arrange and Act
        Memory savedMemory = memoryService.createMemory(
                "Java Learning",
                "Today I learned JPA repository and persistence."
        );

        // Assert that PostgreSQL-generated ID was assigned
        assertNotNull(savedMemory.getId());
        entityManager.flush();
        entityManager.clear();

        // Verify that the memory can be retrieved
        assertTrue(
                memoryRepository.findById(savedMemory.getId()).isPresent()
        );
    }

    @Test
    void shouldRejectBlankTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> memoryService.createMemory("", "Some content")
        );
    }

    @Test
    void shouldRejectBlankContent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> memoryService.createMemory("Java Notes", "   ")
        );
    }

}
