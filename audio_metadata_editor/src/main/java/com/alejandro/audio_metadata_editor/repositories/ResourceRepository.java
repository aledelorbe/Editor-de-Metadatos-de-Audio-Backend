package com.alejandro.audio_metadata_editor.repositories;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface ResourceRepository extends MongoRepository<ResourceEntity, String> {

    List<ResourceEntity> findByCreatedAtBefore(LocalDateTime dateTime);

}
