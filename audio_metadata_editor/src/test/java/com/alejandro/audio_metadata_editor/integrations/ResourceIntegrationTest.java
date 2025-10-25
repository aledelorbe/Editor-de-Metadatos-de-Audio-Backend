package com.alejandro.audio_metadata_editor.integrations;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.repositories.ResourceRepository;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ResourceIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_PATH = "/api/resources";

    private static final String LIST_RESOURCES = "/list-resources";

    private static final String OLDER_THAN = "/list-resources-older-than";

    private static final String SAVE = "/save-resource";


    // To load the data
    @BeforeEach
    void setUp() throws IOException {

        InputStream inputStream = getClass().getResourceAsStream("/resourcesData.json");
        List<ResourceEntity> resources = Arrays.asList(objectMapper.readValue(inputStream, ResourceEntity[].class));

        resourceRepository.saveAll(resources);
    }

    // To reset the data at the end of each test method
    @AfterEach
    void clean() {
        resourceRepository.deleteAll();
    }


    // To test the listResources endpoint
    @Test
    void listResourcesIntegrationTest() {

        // Given
        String resourceInsert = "new_uuid";
        String resourceInsert2 = "new_uuid_2";

        // Create two new records so when we ask the all resources there will be 8 + 2 records
        ResponseEntity<ResourceEntity> response_1 = restTemplate.postForEntity(BASE_PATH + SAVE + "?uuid=" + resourceInsert, null, ResourceEntity.class);
        ResponseEntity<ResourceEntity> response_2 = restTemplate.postForEntity(BASE_PATH + SAVE + "?uuid=" + resourceInsert2, null, ResourceEntity.class);

        // When
        ResponseEntity<ResourceEntity[]> response  = restTemplate.getForEntity(BASE_PATH + LIST_RESOURCES, ResourceEntity[].class);
        List<ResourceEntity> resources = Arrays.asList(response.getBody());

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(resources.isEmpty());
        assertEquals(10, resources.size());
        assertEquals("1L", resources.get(0).getId());
        assertEquals("2023-03-15T14:30:45", resources.get(0).getCreatedAt().toString());
        assertEquals("f47ac10b-58cc-4372-a567-0e02b2c3d479", resources.get(0).getName());

    }

    // To test the save endpoint
    @Test
    void postResourceIntegrationTest() {

        // Given
        String resourceInsert = "new_uuid";
        LocalDateTime beforeCreation = LocalDateTime.now();

        // When
        ResponseEntity<ResourceEntity> response = restTemplate.postForEntity(BASE_PATH + SAVE + "?uuid=" + resourceInsert, null, ResourceEntity.class);
        ResourceEntity newResource = response.getBody();

        // Then
        LocalDateTime afterCreation = LocalDateTime.now();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("new_uuid", newResource.getName());
        assertTrue(!newResource.getCreatedAt().isBefore(beforeCreation) && !newResource.getCreatedAt().isAfter(afterCreation));
    }

    // To test the listResourcesOlderThan endpoint
    @Test
    void listResourcesOlderThanIntegrationTest() {

        // Given
        String resourceInsert = "new_uuid";
        String resourceInsert2 = "new_uuid_2";

        // Create two new records so when we ask the all resources are older than 10 minutes there will be 8 records
        ResponseEntity<ResourceEntity> response_1 = restTemplate.postForEntity(BASE_PATH + SAVE + "?uuid=" + resourceInsert, null, ResourceEntity.class);
        ResponseEntity<ResourceEntity> response_2 = restTemplate.postForEntity(BASE_PATH + SAVE + "?uuid=" + resourceInsert2, null, ResourceEntity.class);

        // When
        ResponseEntity<ResourceEntity[]> response  = restTemplate.getForEntity(BASE_PATH + OLDER_THAN, ResourceEntity[].class);
        List<ResourceEntity> resources = Arrays.asList(response.getBody());

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(resources.isEmpty());
        assertEquals(8, resources.size());
        assertEquals("1L", resources.get(0).getId());
        assertEquals("2023-03-15T14:30:45", resources.get(0).getCreatedAt().toString());
        assertEquals("f47ac10b-58cc-4372-a567-0e02b2c3d479", resources.get(0).getName());

    }

}
