
package com.memoryassistant;

import com.memoryassistant.entity.Memory;
import com.memoryassistant.entity.User;
import com.memoryassistant.repository.MemoryRepository;
import com.memoryassistant.repository.UserRepository;
import com.memoryassistant.service.MemoryService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class MemoryServiceIntegrationTest {

    private static final String TEST_USERNAME = "memory_service_test";

    @Autowired
    private MemoryService memoryService;

    @Autowired
    private MemoryRepository memoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {

        User user = new User();
        user.setUsername(TEST_USERNAME);
        user.setPassword("test-password");

        userRepository.save(user);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        TEST_USERNAME,
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldCreateAndRetrieveMemory() {

        Memory savedMemory = memoryService.createMemory(
                "Java Learning",
                "Today I learned JPA repository and persistence."
        );

        assertNotNull(savedMemory.getId());

        entityManager.flush();
        entityManager.clear();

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
