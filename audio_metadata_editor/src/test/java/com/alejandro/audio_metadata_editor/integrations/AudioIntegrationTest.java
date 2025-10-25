package com.alejandro.audio_metadata_editor.integrations;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.time.LocalDate;
import java.util.Map;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;
import com.alejandro.audio_metadata_editor.dtos.ErrorMessageDTO;
import com.alejandro.audio_metadata_editor.repositories.ResourceRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;


// Note: it's necessary a mp3 file called 'test_uuid_123' on the /upload dir

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class AudioIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ResourceRepository resourceRepository;

    private static final String BASE_PATH = "/api/audios";

    private static final String DETECT_TYPE = "/detect-type";

    private static final String UPLOAD_AUDIO = "/upload-file";

    private static final String EXTRACT_METADATA = "/extract-metadata";

    private static final String UPLOAD_COVER_ART = "/upload-cover-art";

    private static final String CHANGE_METADATA = "/change-metadata";

    private static final String DOWNLOAD_FILE = "/download-file";

    private static final String DELETE_ALL_FILES = "/delete-all-files";


    // --------------------------- detectAudioType ------------------------------

    // To test the detectAudioType endpoint when the file is empty
    @Test
    void postDetectAudioType_EmptyFile_IntegrationTest() {

        // Given
        // Create the empty file
        ByteArrayResource emptyFileResource = new ByteArrayResource(new byte[0]) {
            @Override
            public String getFilename() {
                return "empty.mp3";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", emptyFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<ErrorMessageDTO> response = restTemplate.exchange(
                BASE_PATH + DETECT_TYPE,
                HttpMethod.POST,
                requestEntity,
                ErrorMessageDTO.class
        );

        // Then
        ErrorMessageDTO errorMessageDTO = response.getBody();

        assertEquals("No file has been uploaded", errorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", errorMessageDTO.getError());
        assertEquals(400, errorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), errorMessageDTO.getDateTime().toLocalDate());
    }

    // To test the detectAudioType endpoint when the file has the mp3 format
    @Test
    void postDetectAudioType_WithMp3File_IntegrationTest() {

        // Given
        // Create the mp3 file
        ByteArrayResource audioFileResource = new ByteArrayResource(new byte[20]) {
            @Override
            public String getFilename() {
                return "audio.mp3";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", audioFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<Map> response = restTemplate.exchange(
                BASE_PATH + DETECT_TYPE,
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        // Then
        Map<String, String> responseBody = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(".mp3", responseBody.get("extension"));
    }

    // To test the detectAudioType endpoint when the file has the m4a format
    @Test
    void postDetectAudioType_WithM4aFile_IntegrationTest() {

        // Given
        // Create the m4a file
        ByteArrayResource audioFileResource = new ByteArrayResource(new byte[20]) {
            @Override
            public String getFilename() {
                return "audio.m4a";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", audioFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<Map> response = restTemplate.exchange(
                BASE_PATH + DETECT_TYPE,
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        // Then
        Map<String, String> responseBody = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(".m4a", responseBody.get("extension"));
    }

    // To test the detectAudioType endpoint when the file has the flac format
    @Test
    void postDetectAudioType_WithFlacFile_IntegrationTest() {

        // Given
        // Create the flac file
        ByteArrayResource audioFileResource = new ByteArrayResource(new byte[20]) {
            @Override
            public String getFilename() {
                return "audio.flac";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", audioFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<Map> response = restTemplate.exchange(
                BASE_PATH + DETECT_TYPE,
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        // Then
        Map<String, String> responseBody = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(".flac", responseBody.get("extension"));
    }


    // --------------------------- uploadAudio ------------------------------

    // To test the uploadAudio endpoint when the file is empty
    @Test
    void postUploadAudio_EmptyFile_IntegrationTest() {

        // Given
        // Create the empty file
        ByteArrayResource emptyFileResource = new ByteArrayResource(new byte[0]) {
            @Override
            public String getFilename() {
                return "empty.mp3";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", emptyFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<ErrorMessageDTO> response = restTemplate.exchange(
                BASE_PATH + UPLOAD_AUDIO,
                HttpMethod.POST,
                requestEntity,
                ErrorMessageDTO.class
        );

        // Then
        ErrorMessageDTO errorMessageDTO = response.getBody();

        assertEquals("No file has been uploaded", errorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", errorMessageDTO.getError());
        assertEquals(400, errorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), errorMessageDTO.getDateTime().toLocalDate());
    }

    // The upload file integration test will not be run to prevent polluting the storage.

    // ---------------------------- The extractMetadata endpoint ---------------------------------------------

    // To test the extractMetadata endpoint when the file is empty
    @Test
    void postExtractMetadata_EmptyFile_IntegrationTest() {

        // Given
        // Create the empty file
        ByteArrayResource emptyFileResource = new ByteArrayResource(new byte[0]) {
            @Override
            public String getFilename() {
                return "empty.mp3";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", emptyFileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<ErrorMessageDTO> response = restTemplate.exchange(
                BASE_PATH + EXTRACT_METADATA,
                HttpMethod.POST,
                requestEntity,
                ErrorMessageDTO.class
        );

        // Then
        ErrorMessageDTO errorMessageDTO = response.getBody();

        assertEquals("No file has been uploaded", errorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", errorMessageDTO.getError());
        assertEquals(400, errorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), errorMessageDTO.getDateTime().toLocalDate());
    }

    // The extract metadata integration test will not be run to not storage an audio file

    // ---------------------------- The uploadCoverArt endpoint ---------------------------------------------

    // To test the uploadCoverArt endpoint when the file is empty
    @Test
    void postUploadCoverArt_EmptyFile_IntegrationTest() {

        // Given
        String uuid = "uuid_123";
        // Create the empty file
        ByteArrayResource emptyFileResource = new ByteArrayResource(new byte[0]) {
            @Override
            public String getFilename() {
                return "empty.mp3";
            }
        };

        // Set the file into the request body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", emptyFileResource);
        body.add("uuid", uuid);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        // When
        ResponseEntity<ErrorMessageDTO> response = restTemplate.exchange(
                BASE_PATH + UPLOAD_COVER_ART,
                HttpMethod.POST,
                requestEntity,
                ErrorMessageDTO.class
        );

        // Then
        ErrorMessageDTO errorMessageDTO = response.getBody();

        assertEquals("No file has been uploaded", errorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", errorMessageDTO.getError());
        assertEquals(400, errorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), errorMessageDTO.getDateTime().toLocalDate());
    }

    // The uploadCoverArt integration test will not be run to not storage an image file

    // ---------------------------- The changeMetadata endpoint ---------------------------------------------

    // To test the changeMetadata endpoint when the file is empty
    @Test
    void postChangeMetadata_whenMetadataIsChanged_IntegrationTest() {

        // Given
        String uuid = "test_uuid_123";
        String extension = ".mp3";
        boolean isNewLyrics = true;
        AudioMetadataRequestDTO updateMetadata = new AudioMetadataRequestDTO(
                " new group ",
                " new title ",
                " 10 ",
                " new album ",
                " 2026 ",
                " new genre ",
                " new lyrics ");

        // When
        ResponseEntity<AudioMetadataResponseDTO> response = restTemplate.postForEntity(
                BASE_PATH + CHANGE_METADATA + "?uuid=" + uuid + "&extension=" + extension + "&isNewLyrics=" + isNewLyrics,
                updateMetadata,
                AudioMetadataResponseDTO.class
        );

        // Then
        AudioMetadataResponseDTO responseBody = response.getBody();

        assertEquals("new group", responseBody.getArtist());
        assertEquals("new title", responseBody.getTitle());
        assertEquals("10", responseBody.getTrackNumber());
        assertEquals("new album", responseBody.getAlbum());
        assertEquals("2026", responseBody.getYear());
        assertEquals("new genre", responseBody.getGenre());
        assertEquals("new lyrics", responseBody.getLyrics());
    }

    // ---------------------------- The downloadFile endpoint ---------------------------------------------

    // To test the downloadFile endpoint when the file was not found
    @Test
    void getDownloadFile_whenFileIsNotFound_IntegrationTest() {

        // Given
        String uuid = "uuid_99999";
        String extension = ".mp3";
        String artist = "artist";
        String title = "title";

        // When
        ResponseEntity<?> response = restTemplate.getForEntity(
                BASE_PATH + DOWNLOAD_FILE + "?uuid=" + uuid + "&extension=" + extension + "&artist=" + artist + "&title=" + title,
                Void.class
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    // To test the downloadFile endpoint when the file is downloaded
    @Test
    public void getDownloadFile_whenFileIsDownloaded_IntegrationTest() throws Exception {

        // Given
        String artist = "Artist";
        String title = "song";
        String extension = ".mp3";
        String uuid = "test_uuid_123";

        // When
        ResponseEntity<byte[]> response = restTemplate.getForEntity(BASE_PATH + DOWNLOAD_FILE + "?uuid=" + uuid + "&extension=" + extension + "&artist=" + artist + "&title=" + title,
                byte[].class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        String expectedFileName = artist + " - " + title + extension;
        assertTrue(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains(expectedFileName));
        File tempFile = new File("uploads/test_uuid_123");
        assertEquals(tempFile.length(), response.getBody().length);
    }

    // ---------------------------- The deleteAllFilesByUuid endpoint ---------------------------------------------

    // To test the deleteAllFilesByUuid endpoint
    @Test
    public void getDeleteAllFilesByUuid_IntegrationTest() throws Exception {

        // Given
        String uuid = "uuid_999";

        // When
        ResponseEntity<?> response = restTemplate.getForEntity(BASE_PATH + DELETE_ALL_FILES + "?uuid=" + uuid,
               Void.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

}
