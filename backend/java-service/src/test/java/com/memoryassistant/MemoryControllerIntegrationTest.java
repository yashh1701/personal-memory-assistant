
package com.memoryassistant;

import com.jayway.jsonpath.JsonPath;
import com.memoryassistant.entity.User;
import com.memoryassistant.repository.MemoryRepository;
import com.memoryassistant.repository.UserRepository;
import com.memoryassistant.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MemoryControllerIntegrationTest {

    private static final String YASH_USERNAME = "yash_test";
    private static final String RAHUL_USERNAME = "rahul_test";
    private static final String TEST_PASSWORD = "Test@123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MemoryRepository memoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String yashToken;
    private String rahulToken;

    @BeforeEach
    void setUp() {

        // Clean previous test data.
        memoryRepository.deleteAll();
        userRepository.deleteAll();

        // Create first test user.
        User yash = new User();
        yash.setUsername(YASH_USERNAME);
        yash.setEmail("yash_test@example.com");
        yash.setPassword(passwordEncoder.encode(TEST_PASSWORD));

        // Create second test user.
        User rahul = new User();
        rahul.setUsername(RAHUL_USERNAME);
        rahul.setEmail("rahul_test@example.com");
        rahul.setPassword(passwordEncoder.encode(TEST_PASSWORD));

        userRepository.save(yash);
        userRepository.save(rahul);

        // Generate JWT tokens for both users.
        yashToken = jwtService.generateToken(YASH_USERNAME);
        rahulToken = jwtService.generateToken(RAHUL_USERNAME);
    }

    // Helper method to attach JWT to a request.
    private MockHttpServletRequestBuilder withToken(
            MockHttpServletRequestBuilder request,
            String token) {

        return request.header("Authorization", "Bearer " + token);
    }

    @Test
    void shouldCreateMemory() throws Exception {

        String requestBody = """
                {
                    "title": "Automated Test Memory",
                    "content": "Testing the memory REST API."
                }
                """;

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestBody),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Automated Test Memory"))
                .andExpect(jsonPath("$.content").value("Testing the memory REST API."))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void shouldRejectBlankMemory() throws Exception {

        String requestBody = """
                {
                    "title": "",
                    "content": ""
                }
                """;

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestBody),
                                yashToken
                        )
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetMemoryById() throws Exception {

        String requestBody = """
                {
                    "title": "GET Test Memory",
                    "content": "Testing GET memory API."
                }
                """;

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestBody),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(
                        withToken(get("/api/memories/" + memoryId), yashToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(memoryId))
                .andExpect(jsonPath("$.title").value("GET Test Memory"))
                .andExpect(jsonPath("$.content").value("Testing GET memory API."))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void shouldReturnNotFoundWhenMemoryDoesNotExist() throws Exception {

        mockMvc.perform(
                        withToken(get("/api/memories/999999"), yashToken)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldGetAllMemories() throws Exception {

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "First Test Memory",
                                                    "content": "First memory for GET all test."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Second Test Memory",
                                                    "content": "Second memory for GET all test."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        withToken(get("/api/memories"), yashToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].title").value(
                        hasItems(
                                "First Test Memory",
                                "Second Test Memory"
                        )
                ));
    }

    @Test
    void shouldUpdateMemory() throws Exception {

        String createRequest = """
                {
                    "title": "Original Title",
                    "content": "Original Content"
                }
                """;

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(createRequest),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        Instant createdAt = Instant.parse(
                JsonPath.read(response, "$.createdAt")
        ).truncatedTo(ChronoUnit.MICROS);

        String updateRequest = """
                {
                    "title": "Updated Title",
                    "content": "Updated Content"
                }
                """;

        String updateResponse = mockMvc.perform(
                        withToken(
                                put("/api/memories/" + memoryId)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(updateRequest),
                                yashToken
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(memoryId))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.content").value("Updated Content"))
                .andExpect(jsonPath("$.updatedAt").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Instant updatedResponseCreatedAt = Instant.parse(
                JsonPath.read(updateResponse, "$.createdAt")
        ).truncatedTo(ChronoUnit.MICROS);

        long difference = Math.abs(
                ChronoUnit.NANOS.between(createdAt, updatedResponseCreatedAt)
        );

        assertTrue(difference <= 1_000);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMemoryDoesNotExist() throws Exception {

        String requestBody = """
                {
                    "title": "Updated Title",
                    "content": "Updated Content"
                }
                """;

        mockMvc.perform(
                        withToken(
                                put("/api/memories/999999")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestBody),
                                yashToken
                        )
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidUpdateRequest() throws Exception {

        String createRequest = """
                {
                    "title": "Valid Title",
                    "content": "Valid Content"
                }
                """;

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(createRequest),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        String invalidRequest = """
                {
                    "title": "",
                    "content": ""
                }
                """;

        mockMvc.perform(
                        withToken(
                                put("/api/memories/" + memoryId)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(invalidRequest),
                                yashToken
                        )
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteMemory() throws Exception {

        String createRequest = """
                {
                    "title": "Memory To Delete",
                    "content": "This memory should be deleted."
                }
                """;

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(createRequest),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(
                        withToken(delete("/api/memories/" + memoryId), yashToken)
                )
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        withToken(get("/api/memories/" + memoryId), yashToken)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMemoryDoesNotExist() throws Exception {

        mockMvc.perform(
                        withToken(delete("/api/memories/999999"), yashToken)
                )
                .andExpect(status().isNotFound());
    }

    // Authorization tests: another user must not access Yash's memories.

    @Test
    void shouldNotAllowAnotherUserToGetMemory() throws Exception {

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Yash Private Memory",
                                                    "content": "This belongs to Yash."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(
                        withToken(get("/api/memories/" + memoryId), rahulToken)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotAllowAnotherUserToUpdateMemory() throws Exception {

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Yash Private Memory",
                                                    "content": "Original content."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        String updateRequest = """
                {
                    "title": "Rahul Updated Title",
                    "content": "Rahul changed this content."
                }
                """;

        mockMvc.perform(
                        withToken(
                                put("/api/memories/" + memoryId)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(updateRequest),
                                rahulToken
                        )
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotAllowAnotherUserToDeleteMemory() throws Exception {

        String response = mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Yash Private Memory",
                                                    "content": "This belongs to Yash."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(
                        withToken(delete("/api/memories/" + memoryId), rahulToken)
                )
                .andExpect(status().isNotFound());

        // Verify that Yash's memory still exists.
        mockMvc.perform(
                        withToken(get("/api/memories/" + memoryId), yashToken)
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnOnlyCurrentUsersMemories() throws Exception {

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Yash Memory",
                                                    "content": "Yash's content."
                                                }
                                                """),
                                yashToken
                        )
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        withToken(
                                post("/api/memories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content("""
                                                {
                                                    "title": "Rahul Memory",
                                                    "content": "Rahul's content."
                                                }
                                                """),
                                rahulToken
                        )
                )
                .andExpect(status().isCreated());

        // Yash should see only Yash's memory.
        mockMvc.perform(
                        withToken(get("/api/memories"), yashToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title").value(
                        hasItems("Yash Memory")
                ))
                .andExpect(jsonPath("$[*].title").value(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.hasItem("Rahul Memory")
                        )
                ));

        // Rahul should see only Rahul's memory.
        mockMvc.perform(
                        withToken(get("/api/memories"), rahulToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title").value(
                        hasItems("Rahul Memory")
                ))
                .andExpect(jsonPath("$[*].title").value(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.hasItem("Yash Memory")
                        )
                ));
    }

    @Test
    void shouldBlockUnauthenticatedRequests() throws Exception {

        mockMvc.perform(get("/api/memories"))
                .andExpect(status().is4xxClientError());
    }
}
