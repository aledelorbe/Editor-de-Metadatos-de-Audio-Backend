package com.alejandro.audio_metadata_editor.repositories;

import com.alejandro.audio_metadata_editor.utils.exceptions.FileSaveException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;


@Repository
public class AudioRepository {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    // To the unit tests
    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }


    // Search for the audio file by uuid
    public Optional<File> findFileByUuid(String uuid) {

        File file = new File(uploadDir + uuid);

        if (file.exists()) {
            logger.info("File was found: {}", file.getAbsolutePath());
            return Optional.of(file);
        } else {
            logger.error("File was not found");
            return Optional.empty();
        }
    }

    // To save the audio file
    public void saveNewAudioFile(MultipartFile file, String uuid) {
        try {
            Path filePath = Paths.get(uploadDir + uuid);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileSaveException("Error the file was not saved", e);
        }
    }

    // Overwrite the original file with the temporal file
    public void overwriteOriginalFile(Path tempFile, File file) {
        try {
            Files.copy(tempFile, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileSaveException("Error the file was not overwritten", e);
        }
    }

    // Delete the audio file by uuid
    public void deleteAudioByUuid(String uuid) {
        File directory = new File(uploadDir);

        File file = new File(directory, uuid);
        if (file.exists() && file.isFile()) {
            if (file.delete()) {
                logger.info("Deleted: {}", file.getName());
            }
        }
    }

}
