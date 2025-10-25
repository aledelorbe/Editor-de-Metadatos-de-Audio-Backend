package com.alejandro.audio_metadata_editor.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

import com.alejandro.audio_metadata_editor.data.ResourceData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.services.ResourceService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


@WebMvcTest(ResourceController.class)
class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // To inject the dependency that represents the service to mock
    @MockitoBean
    private ResourceService resourceService;

    private static final String BASE_URL = "/api/resources";
    private static final String SAVE = "/save-resource";
    private static final String OLDER_THAN = "/list-resources-older-than";
    private static final String ALL_RESOURCES = "/list-resources";


    // To test the save endpoint
    @Test
    void postSaveTest() throws Exception {

        // Given
        String new_uuid = "f47ac10b-58cc-4372-a567-0e02b2c3d479";
        when(resourceService.save(anyString())).thenReturn(ResourceData.createResource001());

        // when
        MvcResult result = mockMvc.perform(post(BASE_URL + SAVE + "?uuid=" + new_uuid))

        // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("1L"))
            .andExpect(jsonPath("$.name").value("f47ac10b-58cc-4372-a567-0e02b2c3d479"))
            .andExpect(jsonPath("$.createdAt").value("2023-03-15T14:30:45"))
            .andReturn()
            ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        ResourceEntity newResourceEntity = objectMapper.readValue(jsonString, ResourceEntity.class);

        assertEquals("1L", newResourceEntity.getId());
        assertEquals("f47ac10b-58cc-4372-a567-0e02b2c3d479", newResourceEntity.getName());
        assertEquals(LocalDateTime.of(2023, 3, 15, 14, 30, 45), newResourceEntity.getCreatedAt());

        verify(resourceService).save(any(String.class));
    }

    // To test the getAllResources endpoint
    @Test
    void getAllResourcesTest () throws Exception {

        // Given
        when(resourceService.getAll()).thenReturn(ResourceData.createAllResources());

        // When
        MvcResult result = mockMvc.perform(get(BASE_URL + ALL_RESOURCES))

        // Then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$", hasSize(8)))
            .andExpect(jsonPath("$[1].id").value("2L"))
            .andExpect(jsonPath("$[1].name").value("6ba7b810-9dad-11d1-80b4-00c04fd430c8"))
            .andExpect(jsonPath("$[1].createdAt").value("2024-07-22T09:15:00"))
            .andReturn()
            ;

        // Convert the response to a list of objects
        String jsonString = result.getResponse().getContentAsString();
        List<ResourceEntity> resources = Arrays.asList(objectMapper.readValue(jsonString, ResourceEntity[].class));

        assertFalse(resources.isEmpty());
        assertEquals(8, resources.size());
        assertEquals("2L", resources.get(1).getId());
        assertEquals("6ba7b810-9dad-11d1-80b4-00c04fd430c8", resources.get(1).getName());
        assertEquals(LocalDateTime.of(2024, 7, 22, 9, 15, 0), resources.get(1).getCreatedAt());

        verify(resourceService).getAll();
    }

    // To test the listResourcesOlderThan endpoint
    @Test
    void listResourcesOlderThanTest () throws Exception {

        // Given
        when(resourceService.getResourcesOlderThan10Minutes()).thenReturn(ResourceData.createResourcesOlderThan());

        // When
        MvcResult result = mockMvc.perform(get(BASE_URL + OLDER_THAN))

                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[4].id").value("5L"))
                .andExpect(jsonPath("$[4].name").value("a8098c1a-f86e-11da-bd1a-00112444be1e"))
                .andExpect(jsonPath("$[4].createdAt").value("2024-04-15T06:30:15"))
                .andReturn()
                ;

        // Convert the response to a list of objects
        String jsonString = result.getResponse().getContentAsString();
        List<ResourceEntity> resources = Arrays.asList(objectMapper.readValue(jsonString, ResourceEntity[].class));

        assertFalse(resources.isEmpty());
        assertEquals(5, resources.size());
        assertEquals("5L", resources.get(4).getId());
        assertEquals("a8098c1a-f86e-11da-bd1a-00112444be1e", resources.get(4).getName());
        assertEquals(LocalDateTime.of(2024, 4, 15, 6, 30, 15), resources.get(4).getCreatedAt());

        verify(resourceService).getResourcesOlderThan10Minutes();
    }

}
