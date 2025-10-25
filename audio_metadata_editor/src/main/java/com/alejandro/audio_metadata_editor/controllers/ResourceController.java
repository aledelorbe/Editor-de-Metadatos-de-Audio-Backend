package com.alejandro.audio_metadata_editor.controllers;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.services.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;


    @PostMapping("/save-resource")
    public ResourceEntity saveResource(@RequestParam String uuid) {
        return resourceService.save(uuid);
    }

    @GetMapping("/list-resources-older-than")
    public List<ResourceEntity> listResourcesOlderThan() {
        return resourceService.getResourcesOlderThan10Minutes();
    }

    @GetMapping("/list-resources")
    public List<ResourceEntity> listResources() {
        return resourceService.getAll();
    }

}
