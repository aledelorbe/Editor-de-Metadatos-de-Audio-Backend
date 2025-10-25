package com.alejandro.audio_metadata_editor.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import com.alejandro.audio_metadata_editor.data.AudioMetadataResponseDTOData;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;
import com.alejandro.audio_metadata_editor.dtos.ErrorMessageDTO;
import com.alejandro.audio_metadata_editor.services.AudioService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.Map;


@WebMvcTest(AudioController.class)
public class AudioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // To inject the dependency that represents the service to mock
    @MockitoBean
    private AudioService audioService;

    private static final String BASE_URL = "/api/audios";
    private static final String DETECT_TYPE = "/detect-type";
    private static final String UPLOAD_FILE = "/upload-file";
    private static final String DOWNLOAD_FILE = "/download-file";
    private static final String EXTRACT_METADATA = "/extract-metadata";
    private static final String CHANGE_METADATA = "/change-metadata";
    private static final String UPLOAD_COVER_ART = "/upload-cover-art";
    private static final String DELETE_ALL_FILES = "/delete-all-files";


    // ---------------------------- The detectAudioType endpoint ---------------------------------------------

    // To test the detectAudioType endpoint when the user didn't upload the file
    @Test
    void post_detectAudioType_when_File_is_empty() throws Exception {

        // Given
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]); // Empty MultipartFile (bytes = [])

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + DETECT_TYPE)
                        .file(emptyFile))

        // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No file has been uploaded"))
                .andExpect(jsonPath("$.error").value("File Not Provided Exception"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.dateTime").value(matchesPattern(LocalDate.now() + ".*"))) // today
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        ErrorMessageDTO newErrorMessageDTO = objectMapper.readValue(jsonString, ErrorMessageDTO.class);

        assertEquals("No file has been uploaded", newErrorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", newErrorMessageDTO.getError());
        assertEquals(400, newErrorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), newErrorMessageDTO.getDateTime().toLocalDate());

        assertTrue(emptyFile.isEmpty());

        verify(audioService, never()).getAudioType(any(MultipartFile.class));
    }

    // To test the detectAudioType endpoint when the file has the mp3 format
    @Test
    void post_detectAudioType_with_a_mp3_file() throws Exception {

        // Given
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "song.mp3", "audio/mpeg", new byte[120]);
        String format = ".mp3";
        when(audioService.getAudioType(any(MultipartFile.class))).thenReturn(format);

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + DETECT_TYPE)
                        .file(emptyFile))

                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.extension").value(".mp3"))
                .andReturn()
                ;

        // Convert the response to a map
        String jsonString = result.getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(jsonString, new TypeReference<>() {});

        assertEquals(".mp3", responseMap.get("extension"));

        assertFalse(emptyFile.isEmpty());

        verify(audioService).getAudioType(any(MultipartFile.class));
    }

    // To test the detectAudioType endpoint when the file has the m4a format
    @Test
    void post_detectAudioType_with_a_m4a_file() throws Exception {

        // Given
        MockMultipartFile m4aFile =
                new MockMultipartFile("file", "song.m4a", "audio/mp4", new byte[120]);
        String format = ".m4a";
        when(audioService.getAudioType(any(MultipartFile.class))).thenReturn(format);

        // When
        MvcResult result = mockMvc.perform(multipart(BASE_URL + DETECT_TYPE)
                        .file(m4aFile))
                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.extension").value(".m4a"))
                .andReturn();

        // Convert the response to a map
        String jsonString = result.getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(jsonString, new TypeReference<>() {});

        assertEquals(".m4a", responseMap.get("extension"));
        assertFalse(m4aFile.isEmpty());

        verify(audioService).getAudioType(any(MultipartFile.class));
    }

    // To test the detectAudioType endpoint when the file has the flac format
    @Test
    void post_detectAudioType_with_a_flac_file() throws Exception {

        // Given
        MockMultipartFile flacFile =
                new MockMultipartFile("file", "song.flac", "audio/flac", new byte[120]);
        String format = ".flac";
        when(audioService.getAudioType(any(MultipartFile.class))).thenReturn(format);

        // When
        MvcResult result = mockMvc.perform(multipart(BASE_URL + DETECT_TYPE)
                        .file(flacFile))
                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.extension").value(".flac"))
                .andReturn();

        // Convert the response to a map
        String jsonString = result.getResponse().getContentAsString();
        Map<String, String> responseMap = objectMapper.readValue(jsonString, new TypeReference<>() {});

        assertEquals(".flac", responseMap.get("extension"));
        assertFalse(flacFile.isEmpty());

        verify(audioService).getAudioType(any(MultipartFile.class));
    }

    // ---------------------------- The uploadAudio endpoint ---------------------------------------------

    // To test the uploadAudio endpoint when the user didn't upload the file
    @Test
    void post_uploadAudio_when_File_is_empty() throws Exception {

        // Given
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]); // Empty MultipartFile (bytes = [])

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + UPLOAD_FILE)
                        .file(emptyFile))

                // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No file has been uploaded"))
                .andExpect(jsonPath("$.error").value("File Not Provided Exception"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.dateTime").value(matchesPattern(LocalDate.now() + ".*"))) // today
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        ErrorMessageDTO newErrorMessageDTO = objectMapper.readValue(jsonString, ErrorMessageDTO.class);

        assertEquals("No file has been uploaded", newErrorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", newErrorMessageDTO.getError());
        assertEquals(400, newErrorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), newErrorMessageDTO.getDateTime().toLocalDate());

        assertTrue(emptyFile.isEmpty());

        verify(audioService, never()).saveNewAudioFile(any(MultipartFile.class), anyString());
    }

    // To test the uploadAudio endpoint when the file is uploaded successfully
    @Test
    void post_uploadAudio_when_File_is_upload() throws Exception {

        // Given
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "song.mp3", "audio/mpeg", new byte[120]);
        doNothing().when(audioService).saveNewAudioFile(any(MultipartFile.class), anyString());

        // when
        mockMvc.perform(multipart(BASE_URL + UPLOAD_FILE)
                        .file(emptyFile))

                // Then
                .andExpect(status().isOk())
                ;

        assertFalse(emptyFile.isEmpty());

        verify(audioService).saveNewAudioFile(any(MultipartFile.class), anyString());
    }

    // ---------------------------- The extractMetadata endpoint ---------------------------------------------

    // To test the extractMetadata endpoint when the user didn't upload the file
    @Test
    void post_extractMetadata_when_File_is_empty() throws Exception {

        // Given
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]); // Empty MultipartFile (bytes = [])

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + EXTRACT_METADATA)
                        .file(emptyFile))

                // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No file has been uploaded"))
                .andExpect(jsonPath("$.error").value("File Not Provided Exception"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.dateTime").value(matchesPattern(LocalDate.now() + ".*"))) // today
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        ErrorMessageDTO newErrorMessageDTO = objectMapper.readValue(jsonString, ErrorMessageDTO.class);

        assertEquals("No file has been uploaded", newErrorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", newErrorMessageDTO.getError());
        assertEquals(400, newErrorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), newErrorMessageDTO.getDateTime().toLocalDate());

        assertTrue(emptyFile.isEmpty());

        verify(audioService, never()).saveNewAudioFile(any(MultipartFile.class), anyString());
    }

    // To test the extractMetadata endpoint when the file metadata was extracted
    @Test
    void post_extractMetadata_when_metadata_is_extracted() throws Exception {

        // Given
        MockMultipartFile mp3File =
                new MockMultipartFile("file", "song.mp3", "audio/mpeg", new byte[100]);
        when(audioService.extractMetadata(any(MultipartFile.class))).thenReturn(AudioMetadataResponseDTOData.createAudioMetadata002());

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + EXTRACT_METADATA)
                        .file(mp3File))

                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.artist").value("Red Hot Chili Peppers"))
                .andExpect(jsonPath("$.title").value("Californication"))
                .andExpect(jsonPath("$.album").value("Californication"))
                .andExpect(jsonPath("$.trackNumber").value("05"))
                .andExpect(jsonPath("$.year").value("1999"))
                .andExpect(jsonPath("$.genre").value("Funk Rock"))
                .andExpect(jsonPath("$.uuid").value("uuid_red_001"))
                .andExpect(jsonPath("$.lyrics").value("Psychic spies from China try to steal your mind's elation"))
                .andExpect(jsonPath("$.extension").value(".mp3"))
                .andExpect(jsonPath("$.coverArt").value("url_red_001"))
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        AudioMetadataResponseDTO newAudioMetadataResponseDTO = objectMapper.readValue(jsonString, AudioMetadataResponseDTO.class);

        assertEquals("Red Hot Chili Peppers", newAudioMetadataResponseDTO.getArtist());
        assertEquals("Californication", newAudioMetadataResponseDTO.getTitle());
        assertEquals("Californication", newAudioMetadataResponseDTO.getAlbum());
        assertEquals("05", newAudioMetadataResponseDTO.getTrackNumber());
        assertEquals("1999", newAudioMetadataResponseDTO.getYear());
        assertEquals("Funk Rock", newAudioMetadataResponseDTO.getGenre());
        assertEquals("uuid_red_001", newAudioMetadataResponseDTO.getUuid());
        assertEquals("Psychic spies from China try to steal your mind's elation", newAudioMetadataResponseDTO.getLyrics());
        assertEquals(".mp3", newAudioMetadataResponseDTO.getExtension());
        assertEquals("url_red_001", newAudioMetadataResponseDTO.getCoverArt());

        assertFalse(mp3File.isEmpty());

        verify(audioService).extractMetadata(any(MultipartFile.class));
    }

    // ---------------------------- The uploadCoverArt endpoint ---------------------------------------------

    // To test the uploadCoverArt endpoint when the user didn't upload the file
    @Test
    void post_uploadCoverArt_when_File_is_empty() throws Exception {

        // Given
        String uuid = "unexisting_uuid";
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "empty.mp3", "audio/mpeg", new byte[0]); // Empty MultipartFile (bytes = [])

        // when
        MvcResult result = mockMvc.perform(multipart(BASE_URL + UPLOAD_COVER_ART)
                        .file(emptyFile)
                        .param("uuid", uuid))

                // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No file has been uploaded"))
                .andExpect(jsonPath("$.error").value("File Not Provided Exception"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.dateTime").value(matchesPattern(LocalDate.now() + ".*"))) // today
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        ErrorMessageDTO newErrorMessageDTO = objectMapper.readValue(jsonString, ErrorMessageDTO.class);

        assertEquals("No file has been uploaded", newErrorMessageDTO.getMessage());
        assertEquals("File Not Provided Exception", newErrorMessageDTO.getError());
        assertEquals(400, newErrorMessageDTO.getStatus());
        assertEquals(LocalDate.now(), newErrorMessageDTO.getDateTime().toLocalDate());

        assertTrue(emptyFile.isEmpty());

        verify(audioService, never()).saveNewCoverArt(any(MultipartFile.class), anyString());
    }

    // To test the uploadCoverArt endpoint when the file is uploaded successfully
    @Test
    void post_uploadCoverArt_when_File_is_upload() throws Exception {

        // Given
        String uuid = "valid_uuid";
        MockMultipartFile emptyFile =
                new MockMultipartFile("file", "song.mp3", "audio/mpeg", new byte[120]);

        // when
        mockMvc.perform(multipart(BASE_URL + UPLOAD_COVER_ART)
                        .file(emptyFile)
                        .param("uuid", uuid))

                // Then
                .andExpect(status().isOk())
        ;

        assertFalse(emptyFile.isEmpty());

        verify(audioService).saveNewCoverArt(any(MultipartFile.class), anyString());
    }

    // ---------------------------- The changeMetadata endpoint ---------------------------------------------

    // To test the changeMetadata endpoint when the file metadata was changed
    @Test
    void post_changeMetadata_when_metadata_is_changed() throws Exception {

        // Given
        String extension = ".mp3";
        String uuid = "valid_uuid";
        boolean isLyrics = true;
        boolean isNewCoverArt = true;
        AudioMetadataResponseDTO audioMetadataResponseDTO = AudioMetadataResponseDTOData.createAudioMetadata001();
        AudioMetadataRequestDTO audioMetadataRequestDTO = new AudioMetadataRequestDTO(
                audioMetadataResponseDTO.getArtist(),
                audioMetadataResponseDTO.getTitle(),
                audioMetadataResponseDTO.getTrackNumber(),
                audioMetadataResponseDTO.getAlbum(),
                audioMetadataResponseDTO.getYear(),
                audioMetadataResponseDTO.getGenre(),
                audioMetadataResponseDTO.getLyrics()
        );
        when(audioService.changeMetadata(any(AudioMetadataRequestDTO.class), anyString(), anyString(), anyBoolean(), anyBoolean())).thenReturn(audioMetadataResponseDTO);

        // when
        MvcResult result = mockMvc.perform(post(BASE_URL + CHANGE_METADATA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(audioMetadataRequestDTO))
                        .param("extension", extension)
                        .param("uuid", uuid)
                        .param("isLyrics", String.valueOf(isLyrics))
                        .param("isNewCoverArt", String.valueOf(isNewCoverArt)))

                // Then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.artist").value("Enjambre"))
                .andExpect(jsonPath("$.title").value("Elemento"))
                .andExpect(jsonPath("$.album").value("Huespedes del orbe"))
                .andExpect(jsonPath("$.trackNumber").value("09"))
                .andExpect(jsonPath("$.year").value("2012"))
                .andExpect(jsonPath("$.genre").value("Indie Rock"))
                .andExpect(jsonPath("$.uuid").value("uuid_123"))
                .andExpect(jsonPath("$.lyrics").value("yo me alejo pero no...."))
                .andExpect(jsonPath("$.extension").value(".mp3"))
                .andExpect(jsonPath("$.coverArt").value("url_123"))
                .andReturn()
                ;

        // Convert the response to an object
        String jsonString = result.getResponse().getContentAsString();
        AudioMetadataResponseDTO newAudioMetadataResponseDTO = objectMapper.readValue(jsonString, AudioMetadataResponseDTO.class);

        assertEquals("Enjambre", newAudioMetadataResponseDTO.getArtist());
        assertEquals("Elemento", newAudioMetadataResponseDTO.getTitle());
        assertEquals("Huespedes del orbe", newAudioMetadataResponseDTO.getAlbum());
        assertEquals("09", newAudioMetadataResponseDTO.getTrackNumber());
        assertEquals("2012", newAudioMetadataResponseDTO.getYear());
        assertEquals("Indie Rock", newAudioMetadataResponseDTO.getGenre());
        assertEquals("uuid_123", newAudioMetadataResponseDTO.getUuid());
        assertEquals("yo me alejo pero no....", newAudioMetadataResponseDTO.getLyrics());
        assertEquals(".mp3", newAudioMetadataResponseDTO.getExtension());
        assertEquals("url_123", newAudioMetadataResponseDTO.getCoverArt());

        verify(audioService).changeMetadata(any(AudioMetadataRequestDTO.class), anyString(), anyString(), anyBoolean(), anyBoolean());
    }

    // ---------------------------- The download endpoint ---------------------------------------------

    // To test the download endpoint when the file is found
    @Test
    void get_downloadFile_shouldReturnOk_whenResourceExists() throws Exception {

        // Given
        String artist = "Kurt Cobain";
        String title = "Tek it";
        String extension = ".mp3";
        String uuid = "valid_uuid";
        Resource resourceMock = mock(Resource.class);
        when(audioService.downloadFile(uuid)).thenReturn(resourceMock);

        // When & Then
        mockMvc.perform(get(BASE_URL + DOWNLOAD_FILE)
                        .param("artist", artist)
                        .param("title", title)
                        .param("extension", extension)
                        .param("uuid", uuid))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"" + artist + " - " + title + extension + "\""));

        verify(audioService).downloadFile(uuid);
    }

    // ---------------------------- The deleteAllFilesByUuid endpoint ---------------------------------------------

    @Test
    void deleteAllFilesByUuid_shouldReturnOk() throws Exception {

        // Given
        String uuid = "valid_uuid";
        doNothing().when(audioService).deleteAllFilesByUuid(uuid);

        // When & Then
        mockMvc.perform(get(BASE_URL + DELETE_ALL_FILES)
                        .param("uuid", uuid))
                .andExpect(status().isOk());

        verify(audioService).deleteAllFilesByUuid(uuid);
    }

}
