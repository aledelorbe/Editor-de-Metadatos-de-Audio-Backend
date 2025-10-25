package com.alejandro.audio_metadata_editor.data;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


// The class that contains the data to be mocked in the service and controller methods
public class ResourceData {

    public static final List<String> idsValid = Arrays.asList("1L", "2L", "3L", "4L", "5L", "6L", "7L", "8L");

    public static ResourceEntity createResource001() {
        return new ResourceEntity(idsValid.get(0), "f47ac10b-58cc-4372-a567-0e02b2c3d479", LocalDateTime.of(2023, 3, 15, 14, 30, 45));
    }

    public static ResourceEntity createResource002() {
        return new ResourceEntity(idsValid.get(1), "6ba7b810-9dad-11d1-80b4-00c04fd430c8", LocalDateTime.of(2024, 7, 22, 9, 15, 0));
    }

    public static ResourceEntity createResource003() {
        return new ResourceEntity(idsValid.get(2), "550e8400-e29b-41d4-a716-446655440000", LocalDateTime.of(2022, 12, 31, 23, 59, 59));
    }

    public static ResourceEntity createResource004() {
        return new ResourceEntity(idsValid.get(3), "123e4567-e89b-12d3-a456-426614174000", LocalDateTime.of(2023, 1, 1, 0, 0, 0));
    }

    public static ResourceEntity createResource005() {
        return new ResourceEntity(idsValid.get(4), "a8098c1a-f86e-11da-bd1a-00112444be1e", LocalDateTime.of(2024, 4, 15, 6, 30, 15));
    }

    public static ResourceEntity createResource006() {
        return new ResourceEntity(idsValid.get(5), "f81d4fae-7dec-11d0-a765-00a0c91e6bf6", LocalDateTime.of(2025, 2, 10, 11, 45, 30));
    }

    public static ResourceEntity createResource007() {
        return new ResourceEntity(idsValid.get(6), "7c9e6679-7425-40de-944b-e07fc1f90ae7", LocalDateTime.of(2023, 8, 5, 18, 20, 0));
    }

    public static ResourceEntity createResource008() {
        return new ResourceEntity(idsValid.get(7), "16fd2706-8baf-433b-82eb-8c7fada847da", LocalDateTime.of(2024, 11, 30, 5, 10, 50));
    }

    public static List<ResourceEntity> createResourcesOlderThan() {
        return Arrays.asList(createResource001(), createResource002(), createResource003(), createResource004(), createResource005());
    }

    public static List<ResourceEntity> createAllResources() {
        return Arrays.asList(
                createResource001(),
                createResource002(),
                createResource003(),
                createResource004(),
                createResource005(),
                createResource006(),
                createResource007(),
                createResource008()
        );
    }

}
