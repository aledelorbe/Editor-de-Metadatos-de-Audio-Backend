package com.alejandro.audio_metadata_editor.services;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.repositories.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class ResourceServiceImp implements ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;


    @Override
    public ResourceEntity save(String uuid) {
        ResourceEntity resourceEntity = new ResourceEntity();

        resourceEntity.setName(uuid);

        return resourceRepository.save(resourceEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ResourceEntity> getResourcesOlderThan10Minutes() {
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        return resourceRepository.findByCreatedAtBefore(tenMinutesAgo);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ResourceEntity> getAll() {
        return resourceRepository.findAll();
    }

    @Transactional
    @Override
    public void deleteAll(List<ResourceEntity> resources) {
        resourceRepository.deleteAll(resources);
    }

}
