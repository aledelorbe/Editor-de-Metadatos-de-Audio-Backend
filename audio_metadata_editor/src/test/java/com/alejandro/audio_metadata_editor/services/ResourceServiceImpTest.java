package com.alejandro.audio_metadata_editor.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import com.alejandro.audio_metadata_editor.data.ResourceData;
import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.repositories.ResourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
public class ResourceServiceImpTest {

    // To create a mock
    @Mock
    ResourceRepository resourceRepository;

    // To create a service object with the injection of a mock
    @InjectMocks
    ResourceServiceImp resourceService;


    // To test the save method
    @Test
    void saveTest() {

        // Given
        when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(ResourceData.createResource003());

        // when
        ResourceEntity newResource = resourceService.save("any uuid");

        // then
        assertEquals("3L", newResource.getId());
        assertEquals("550e8400-e29b-41d4-a716-446655440000", newResource.getName());
        assertEquals(LocalDateTime.of(2022, 12, 31, 23, 59, 59), newResource.getCreatedAt());

        verify(resourceRepository).save(any(ResourceEntity.class));
    }

    // To test the findAll method
    @Test
    void findAllTest() {

        // Given
        when(resourceRepository.findAll()).thenReturn(ResourceData.createAllResources());

        // when
        List<ResourceEntity> resources = resourceService.getAll();

        // then
        assertNotNull(resources);
        assertEquals(8, resources.size());
        assertEquals("2L", resources.get(1).getId());
        assertEquals("6ba7b810-9dad-11d1-80b4-00c04fd430c8", resources.get(1).getName());
        assertEquals(LocalDateTime.of(2024, 7, 22, 9, 15, 0), resources.get(1).getCreatedAt());

        verify(resourceRepository).findAll();
    }

    // To test the getResourcesOlderThan10Minutes method
    @Test
    void getResourcesOlderThan10MinutesTest() {

        // Given
        when(resourceRepository.findByCreatedAtBefore(any(LocalDateTime.class))).thenReturn(ResourceData.createResourcesOlderThan());

        // when
        List<ResourceEntity> resources = resourceService.getResourcesOlderThan10Minutes();

        // then
        assertNotNull(resources);
        assertEquals(5, resources.size());
        assertEquals("5L", resources.get(4).getId());
        assertEquals("a8098c1a-f86e-11da-bd1a-00112444be1e", resources.get(4).getName());
        assertEquals(LocalDateTime.of(2024, 4, 15, 6, 30, 15), resources.get(4).getCreatedAt());

        verify(resourceRepository).findByCreatedAtBefore(any(LocalDateTime.class));
    }

    @Test
    void deleteAllTest() {
        // given
        List<ResourceEntity> resources = ResourceData.createResourcesOlderThan();

        // when
        resourceService.deleteAll(resources);

        // then
        verify(resourceRepository).deleteAll(resources);
    }

}
