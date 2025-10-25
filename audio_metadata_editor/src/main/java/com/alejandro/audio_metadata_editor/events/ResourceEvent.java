package com.alejandro.audio_metadata_editor.events;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;


// This class extends the 'AbstractMongoEventListener' class to use lifecycle events.
@Component
public class ResourceEvent extends AbstractMongoEventListener<ResourceEntity> {

    // To do certain actions when an object of the class ResourceEntity is saved (created)
    @Override
    public void onBeforeConvert(BeforeConvertEvent<ResourceEntity> event) {
        ResourceEntity currentResource = event.getSource(); // get the object that is firing the event.

        // It's a create operation
        if (currentResource.getId() == null) {

            currentResource.setCreatedAt(LocalDateTime.now());
        }
    }

}
