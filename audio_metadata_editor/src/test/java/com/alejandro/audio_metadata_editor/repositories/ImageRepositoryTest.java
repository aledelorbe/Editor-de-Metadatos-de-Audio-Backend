package com.alejandro.audio_metadata_editor.repositories;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.alejandro.audio_metadata_editor.utils.exceptions.AudioProcessingException;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileSaveException;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.datatype.Artwork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class ImageRepositoryTest {

    private ImageRepository imageRepository;

    @BeforeEach
    void setUp() {
        this.imageRepository = new ImageRepository();
    }

    // ----------------------------- findFileByUuid --------------------------------

    // To test the findFileByUuid method when the directory doesn't exist
    @Test
    void findImageByUuid_directoryDoesNotExist() {
        // Given
        imageRepository.setUploadDir("nonexistentDir");

        // When
        Optional<File> result = imageRepository.findImageByUuid("image123");

        // Then
        assertTrue(result.isEmpty());
    }

    // To test the findFileByUuid method when the directory exists and the file is found
    @Test
    void findImageByUuid_fileExists(@TempDir Path tempDir) throws IOException {

        // Given
        imageRepository.setUploadDir(tempDir.toString());

        // Create the file
        File file = new File(tempDir.toFile(), "uuid123.jpg");
        assertTrue(file.createNewFile());

        // When
        Optional<File> result = imageRepository.findImageByUuid("uuid123");

        // Then
        assertTrue(result.isPresent());
        assertEquals(file.getAbsolutePath(), result.get().getAbsolutePath());
    }

    // To test the findFileByUuid method when the directory exists and the file was not found
    @Test
    void findImageByUuid_noMatchingFile(@TempDir Path tempDir) throws IOException {
        // Given
        imageRepository.setUploadDir(tempDir.toString());

        // Create the file with an invalid format
        File file = new File(tempDir.toFile(), "uuid123.gif");
        assertTrue(file.createNewFile());

        // When
        Optional<File> result = imageRepository.findImageByUuid("uuid123");

        // Then
        assertTrue(result.isEmpty());
    }


    // ----------------------------- saveNewAudioFile --------------------------------

    // To test the method when the file was saved with its original extension
    @Test
    void saveNewCoverArt_FileSaves_WithOriginalExtension(@TempDir Path tempDir) {
        // Given
        imageRepository.setUploadDir(tempDir.toString() + File.separator);

        String uuid = "12345_";
        MockMultipartFile mockFile = new MockMultipartFile(
                "file", "cover.png", "image/png", "fake image content".getBytes()
        );

        // When
        imageRepository.saveNewCoverArt(mockFile, uuid);

        // Then
        File savedFile = tempDir.resolve(uuid + "new_image.png").toFile();
        assertTrue(savedFile.exists());
        assertTrue(savedFile.length() > 0);
    }

    // To test the method when the file was saved with its default extension
    @Test
    void saveNewCoverArt_FileSaves_WithDefaultExtension(@TempDir Path tempDir) {
        // Given
        imageRepository.setUploadDir(tempDir.toString() + File.separator);

        String uuid = "67890_";
        MockMultipartFile mockFile = new MockMultipartFile(
                "file", "cover", "image/jpeg", "fake content".getBytes()
        );

        // When
        imageRepository.saveNewCoverArt(mockFile, uuid);

        // Then
        File savedFile = tempDir.resolve(uuid + "new_image.jpg").toFile();
        assertTrue(savedFile.exists());
    }

    // To test the method when the method returns an exception
    @Test
    void saveNewCoverArt_whenIOException_throwsFileSaveException() {
        // Given
        imageRepository.setUploadDir("/some/dir/");

        MockMultipartFile mockFile = new MockMultipartFile(
                "file", "cover.png", "image/png", "fake content".getBytes()
        );

        // Mock Files.copy(InputStream, Path, CopyOption...)
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.copy(any(InputStream.class), any(Path.class), any()))
                    .thenThrow(new IOException("Mocked IO exception"));

            // When & Then
            assertThrows(FileSaveException.class, () ->
                    imageRepository.saveNewCoverArt(mockFile, "uuid_"));
        }
    }

    // ----------------------------- saveCoverArt --------------------------------

    // To test the method when the coverArt was saved
    @Test
    void saveCoverArt_whenArtworkExists_savesFile() throws IOException {

        // When
        Artwork artwork = mock(Artwork.class);
        byte[] imageData = "test-image".getBytes();
        when(artwork.getBinaryData()).thenReturn(imageData);
        when(artwork.getMimeType()).thenReturn("image/png");

        // Mock del Tag
        Tag tag = mock(Tag.class);
        when(tag.getFirstArtwork()).thenReturn(artwork);

        String uuid = "12345";

        // When
        String resultPath = imageRepository.saveCoverArt(tag, uuid);

        assertNotNull(resultPath);
        File file = new File(resultPath);
        assertTrue(file.exists());

        // Then
        byte[] fileData = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(fileData);
        }
        assertArrayEquals(imageData, fileData);

        verify(tag, times(1)).getFirstArtwork();
        verify(artwork, times(1)).getBinaryData();
        verify(artwork, times(1)).getMimeType();
    }

    // To test the method when the coverArt was not saved because the
    // there isn't a coverArt
    @Test
    void saveCoverArt_whenNoArtwork() {

        // Given
        Tag tag = mock(Tag.class);
        when(tag.getFirstArtwork()).thenReturn(null);
        String uuid = "12345";

        // When
        String result = imageRepository.saveCoverArt(tag, uuid);

        // Then
        assertNull(result);
    }

    // To test the method when the method throws an exception
    @Test
    void saveCoverArt_whenIOException() {

        // Given
        Artwork artwork = mock(Artwork.class);
        when(artwork.getBinaryData()).thenReturn("data".getBytes());
        when(artwork.getMimeType()).thenReturn("image/png");

        Tag tag = mock(Tag.class);
        when(tag.getFirstArtwork()).thenReturn(artwork);

        imageRepository.setUploadDir("/invalid-dir/");
        String uuid = "12345";

        // When
        AudioProcessingException exception = assertThrows(AudioProcessingException.class,
                () -> imageRepository.saveCoverArt(tag, uuid));

        // Then
        assertTrue(exception.getMessage().contains("I/O error"));
    }


    // ----------------------------- deleteImageByUuid --------------------------------

    private final String[] extensions = {".jpg", ".jpeg", ".png"};
    private final String uuid = "test-image";


    // To test the method when the file was deleted
    @Test
    void deleteImageByUuid_deletedSuccessfully(@TempDir File tempDir) throws IOException {

        // Given
        for (String ext : extensions) {
            File file = new File(tempDir, uuid + ext);
            assertTrue(file.createNewFile());
        }
        imageRepository.setUploadDir(tempDir.getAbsolutePath());

        // When
        imageRepository.deleteImageByUuid(uuid);

        // Then
        for (String ext : extensions) {
            File file = new File(tempDir, uuid + ext);
            assertFalse(file.exists());
        }
    }

    // To test the method when the file doesn't exist
    @Test
    void deleteImage_fileDoesNotExist(@TempDir File tempDir) {

        // Given
        imageRepository.setUploadDir(tempDir.getAbsolutePath());

        // When & Then
        assertDoesNotThrow(() -> imageRepository.deleteImageByUuid("nonexistent-uuid"));
    }

    // To test the method when it is a directory
    @Test
    void deleteImage_fileIsDirectory_notDeleted(@TempDir File tempDir) {

        // Given
        for (String ext : extensions) {
            File dir = new File(tempDir, uuid + ext);
            assertTrue(dir.mkdir());
        }

        imageRepository.setUploadDir(tempDir.getAbsolutePath());

        // When
        imageRepository.deleteImageByUuid(uuid);

        // Then
        for (String ext : extensions) {
            File dir = new File(tempDir, uuid + ext);
            assertTrue(dir.exists());
            assertTrue(dir.isDirectory());
        }
    }

}
