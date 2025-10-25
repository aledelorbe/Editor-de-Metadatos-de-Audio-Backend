package com.alejandro.audio_metadata_editor.jobs;

import com.alejandro.audio_metadata_editor.entities.ResourceEntity;
import com.alejandro.audio_metadata_editor.services.AudioServiceImp;
import com.alejandro.audio_metadata_editor.services.ResourceServiceImp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.List;


@Component
public class StorageManagement {

    // To Inject the service dependency
    @Autowired
    private AudioServiceImp audioService;

    // To Inject the service dependency
    @Autowired
    private ResourceServiceImp resourceService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    // This task is executed each hour
//    @Scheduled(fixedRate = 60000*5) // for testing
    @Scheduled(fixedRate = 60000*60)
    public void cleanStorage() {
        StopWatch stopWatch = new StopWatch("CleanStorage Job");
        logger.info("JOB STARTED: DELETING RESOURCES");

        stopWatch.start("Query resources from DB");
        List<ResourceEntity> resources = resourceService.getResourcesOlderThan10Minutes();
        stopWatch.stop();

        stopWatch.start("Delete files from storage");
        for(ResourceEntity resource: resources) {
            audioService.deleteAllFilesByUuid(resource.getName());
        }
        stopWatch.stop();

        stopWatch.start("Delete records from DB");
        resourceService.deleteAll(resources);
        stopWatch.stop();

        logger.info("JOB FINISHED: DELETING RESOURCES");
        logger.info("{} resources were deleted in {} milliseconds", resources.size(), stopWatch.getTotalTimeMillis());
        logger.info("Execution details: {}", stopWatch.prettyPrint());
    }

}
