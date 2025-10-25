package com.alejandro.audio_metadata_editor.controllers;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.services.AudioService;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileNotProvidedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@RestController // To create an api rest.
@RequestMapping("/api/audios") // To create a base path.
public class AudioController {

    // To Inject the service dependency
    @Autowired
    private AudioService audioService;


    // To determinate the audio type
    @PostMapping("/detect-type")
    public ResponseEntity<?> detectAudioType(@RequestParam(value = "file", required = false) MultipartFile file) {

        // Valid
        if (file == null || file.isEmpty()) {
            throw new FileNotProvidedException("No file has been uploaded");
        }

        String audioType = audioService.getAudioType(file);

        Map<String, String> map = new HashMap<>();

        map.put("extension", audioType);

        return ResponseEntity.ok(map);
    }

    // To upload the audio file to the server
    @PostMapping("/upload-file")
    public ResponseEntity<String> uploadAudio(@RequestParam(value = "file", required = false) MultipartFile file) {

        // Valid
        if (file == null || file.isEmpty()) {
            throw new FileNotProvidedException("No file has been uploaded");
        }

        audioService.saveNewAudioFile(file, UUID.randomUUID().toString());
        return ResponseEntity.ok().build();
    }

    // To extract metadata of the audio file
    @PostMapping("/extract-metadata")
    public ResponseEntity<?> extractMetadata(@RequestParam(value = "file", required = false) MultipartFile file) {

        // Valid
        if (file == null || file.isEmpty()) {
            throw new FileNotProvidedException("No file has been uploaded");
        }

        return ResponseEntity.ok(audioService.extractMetadata(file));
    }

    // To upload the new cover art
    // Note: It usually uses a square image, for example 500x500 pixels or larger to ensure it looks good on the players. ****
    @PostMapping("/upload-cover-art")
    public ResponseEntity<String> uploadCoverArt(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam String uuid
    ) {

        // Valid
        if (file == null || file.isEmpty()) {
            throw new FileNotProvidedException("No file has been uploaded");
        }

        audioService.saveNewCoverArt(file, uuid);
        return ResponseEntity.ok().build();
    }

    // To change metadata of the audio file
    @PostMapping("/change-metadata")
    public ResponseEntity<?> changeMetadata(
            @RequestBody AudioMetadataRequestDTO updateMetadata,
            @RequestParam String extension,
            @RequestParam String uuid,
            @RequestParam(required = false) boolean isNewLyrics,
            @RequestParam(required = false) boolean isNewCoverArt
    ) {
        return ResponseEntity.ok(audioService.changeMetadata(updateMetadata, extension, uuid, isNewLyrics, isNewCoverArt));
    }

    // To download the audio file from the server
    @GetMapping("/download-file")
    public ResponseEntity<?> downloadFile(
            @RequestParam String artist,
            @RequestParam String title,
            @RequestParam String extension,
            @RequestParam String uuid
    ) {
        Resource resource = audioService.downloadFile(uuid);

        String newFileName = artist + " - " + title + extension;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + newFileName + "\"")
                .body(resource);
    }

    @GetMapping("/delete-all-files")
    public ResponseEntity<?> deleteAllFilesByUuid(
            @RequestParam String uuid
    ) {
        audioService.deleteAllFilesByUuid(uuid);
        return ResponseEntity.ok().build();
    }

}
