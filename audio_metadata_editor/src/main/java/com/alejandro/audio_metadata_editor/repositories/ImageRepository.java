package com.alejandro.audio_metadata_editor.repositories;

import com.alejandro.audio_metadata_editor.utils.exceptions.AudioProcessingException;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileSaveException;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.datatype.Artwork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;


@Repository
public class ImageRepository {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    // To the unit tests
    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }


    // Search for the image file by uuid
    public Optional<File> findImageByUuid(String uuid) {

        File directory = new File(uploadDir);
        if (!directory.exists() || !directory.isDirectory()) {
            return Optional.empty();
        }

        // Supported extensions
        String[] extensions = {".jpg", ".jpeg", ".png"};
        for (String ext : extensions) {
            File file = new File(directory, uuid + ext);
            if (file.exists() && file.isFile()) {
                return Optional.of(file);
            }
        }

        return Optional.empty();
    }

    // To save the new cover art
    public void saveNewCoverArt(MultipartFile file, String uuid) {
        try {
            String originalFileName = file.getOriginalFilename();
            String format = ".jpg"; // Default format

            if (originalFileName != null && originalFileName.contains(".")) {
                format = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            Path filePath = Paths.get(uploadDir + uuid + "new_image" + format);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileSaveException("Error the file was not saved", e);
        }
    }

    public String saveCoverArt(Tag tag, String uuid) {

        // Get the covert art
        Artwork artwork = tag.getFirstArtwork();

        if (artwork != null) {
            try {
                // Get the bytes of the image
                byte[] imageData = artwork.getBinaryData();

                // save the image
                String format = artwork.getMimeType().split("/")[1];
                String url = uploadDir + uuid + "_image." + format;
                FileOutputStream fos = new FileOutputStream(url);
                fos.write(imageData);
                fos.close();

                logger.info("Cover art extracted successfully.");
                return url;
            } catch (IOException e) {
                throw new AudioProcessingException("I/O error while processing file", e);
            }
        } else {
            logger.warn("The cover art was not found");
            return null;
        }
    }

    public void deleteImageByUuid(String uuid) {
        File directory = new File(uploadDir);

        // Supported extensions
        String[] extensions = {".jpg", ".jpeg", ".png"};

        for (String ext : extensions) {
            File file = new File(directory, uuid + ext);
            if (file.exists() && file.isFile()) {
                if (file.delete()) {
                    logger.info("Deleted: {}", file.getName());
                }
            }
        }
    }

}
