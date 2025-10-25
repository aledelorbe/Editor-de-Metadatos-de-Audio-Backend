package com.alejandro.audio_metadata_editor.repositories;

import static org.junit.jupiter.api.Assertions.*;

import com.alejandro.audio_metadata_editor.utils.exceptions.FileSaveException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class AudioRepositoryTest {

    // ----------------------------- findFileByUuid --------------------------------

    // To test the findFileByUuid method when the method returns a valid optional value
    @Test
    void findFileByUuid_whenReturnsValidOptionalValue(@TempDir Path tempDir) throws IOException {

        // Given
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir(tempDir.toString() + File.separator);

        // Create the file
        File existingFile = new File(tempDir.toFile(), "test.mp3");
        existingFile.createNewFile();

        // When
        Optional<File> result = audioRepository.findFileByUuid("test.mp3");

        // Then
        assertTrue(result.isPresent());
        assertEquals(existingFile.getAbsolutePath(), result.get().getAbsolutePath());
    }

    // To test the findFileByUuid method when the method returns an empty optional value
    @Test
    void findFileByUuid_whenReturnsEmptyOptionalValue(@TempDir Path tempDir) {

        // Given
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir(tempDir.toString() + File.separator);

        // When
        Optional<File> result = audioRepository.findFileByUuid("nonexistent.mp3");

        // Then
        assertTrue(result.isEmpty());
    }

    // ----------------------------- saveNewAudioFile --------------------------------

    // To test the saveNewAudioFile method when the file was saved
    @Test
    void saveNewAudioFile_WhenSaveFileSuccessfully(@TempDir Path tempDir) {

        // Given
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir(tempDir.toString() + File.separator);

        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.mp3",
                "audio/mpeg",
                "dummy content".getBytes()
        );

        // When
        audioRepository.saveNewAudioFile(multipartFile, "test.mp3");

        // Then
        File savedFile = new File(tempDir.toFile(), "test.mp3");
        assertTrue(savedFile.exists());
        assertEquals(multipartFile.getSize(), savedFile.length());
    }

    // To test the saveNewAudioFile method when the method throws the fileSave Exception
    @Test
    void saveNewAudioFile_WhenThrowsFileSaveException() {
        // Given
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir("/path/that/doesn't/exist/");

        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.mp3",
                "audio/mpeg",
                "dummy content".getBytes()
        );

        // When / Then
        assertThrows(FileSaveException.class, () ->
                audioRepository.saveNewAudioFile(multipartFile, "test.mp3")
        );
    }

    // ----------------------------- overwriteOriginalFile --------------------------------

    // To test the overwriteOriginalFile method when the method was success
    @Test
    void overwriteOriginalFile_success(@TempDir Path tempDir) throws IOException {

        // Given
        AudioRepository audioRepository = new AudioRepository();

        // The original file
        File original = new File(tempDir.toFile(), "original.mp3");
        Files.write(original.toPath(), "original content".getBytes());

        // Temporal file
        Path tempFile = tempDir.resolve("temp.mp3");
        Files.write(tempFile, "new content".getBytes());

        // When
        audioRepository.overwriteOriginalFile(tempFile, original);

        // Then
        String content = Files.readString(original.toPath());
        assertEquals("new content", content);
    }

    // To test the overwriteOriginalFile method when the method throws the fileSave Exception
    @Test
    void overwriteOriginalFile_ioException_throwsFileSaveException() {
        AudioRepository audioRepository = new AudioRepository();

        Path tempFile = Path.of("/path/that/doesn't/exist/temp.mp3");
        File original = new File("/path/that/doesn't/exist/original.mp3");

        assertThrows(FileSaveException.class, () ->
                audioRepository.overwriteOriginalFile(tempFile, original)
        );
    }

    // ----------------------------- deleteAudioByUuid --------------------------------

    // To test the deleteAudioByUuid method when the file was deleted
    @Test
    void deleteAudioByUuid_fileExists_fileDeleted(@TempDir Path tempDir) throws IOException {

        // Given
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir(tempDir.toString() + File.separator);

        // Create the file
        File file = new File(tempDir.toFile(), "test.mp3");
        file.createNewFile();
        assertTrue(file.exists());
        assertTrue(file.isFile());

        // When
        audioRepository.deleteAudioByUuid("test.mp3");

        // Then
        assertFalse(file.exists());
    }

    // To test the deleteAudioByUuid method when the file was not found
    @Test
    void deleteAudioByUuid_fileDoesNotExist_noException(@TempDir Path tempDir) {
        AudioRepository audioRepository = new AudioRepository();
        audioRepository.setUploadDir(tempDir.toString() + File.separator);

        assertDoesNotThrow(() -> audioRepository.deleteAudioByUuid("nonexistent.mp3"));
    }

}
