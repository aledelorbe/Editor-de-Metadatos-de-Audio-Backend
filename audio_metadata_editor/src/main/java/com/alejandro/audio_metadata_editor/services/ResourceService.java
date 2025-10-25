package com.alejandro.audio_metadata_editor.services;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;

import java.util.List;

public interface ResourceService {

    // Declaration of methods to use in 'serviceImp' file

    // -----------------------------
    // Methods for the resource entity
    // -----------------------------

    ResourceEntity save(String uuid);

    List<ResourceEntity> getResourcesOlderThan10Minutes();

    List<ResourceEntity> getAll();

    void deleteAll(List<ResourceEntity> resources);

}
