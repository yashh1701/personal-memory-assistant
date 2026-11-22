package com.memoryassistant;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateMemory() throws Exception {

        String requestBody = """
                {
                    "title": "Automated Test Memory",
                    "content": "Testing the memory REST API."
                }
                """;

        mockMvc.perform(
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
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
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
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
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(
                        get("/api/memories/" + memoryId)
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
                        get("/api/memories/999999")
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldGetAllMemories() throws Exception {

        mockMvc.perform(
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "title": "First Test Memory",
                                        "content": "First memory for GET all test."
                                    }
                                    """)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "title": "Second Test Memory",
                                        "content": "Second memory for GET all test."
                                    }
                                    """)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        get("/api/memories")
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
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequest)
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
                        put("/api/memories/" + memoryId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateRequest)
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
                        put("/api/memories/999999")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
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
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequest)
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
                        put("/api/memories/" + memoryId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidRequest)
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
                        post("/api/memories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequest)
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number memoryIdNumber = JsonPath.read(response, "$.id");
        Long memoryId = memoryIdNumber.longValue();

        mockMvc.perform(delete("/api/memories/" + memoryId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/memories/" + memoryId)).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMemoryDoesNotExist() throws Exception {

        mockMvc.perform(delete("/api/memories/999999")).andExpect(status().isNotFound());
    }
}