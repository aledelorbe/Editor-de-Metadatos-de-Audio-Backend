package com.alejandro.audio_metadata_editor.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;
import com.alejandro.audio_metadata_editor.repositories.AudioRepository;
import com.alejandro.audio_metadata_editor.repositories.ImageRepository;
import com.alejandro.audio_metadata_editor.utils.exceptions.AudioProcessingException;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileNotFound;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileSaveException;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.audio.exceptions.CannotReadException;
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagException;
import org.jaudiotagger.tag.datatype.Artwork;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;


@ExtendWith(MockitoExtension.class)
public class AudioServiceImpTest {

    // To create a mock
    @Mock
    AudioRepository audioRepository;

    // To create a mock
    @Mock
    ImageRepository imageRepository;

    // To create a service object with the injection of a mock
    @InjectMocks
    AudioServiceImp audioService;

    // To create a service object with the injection of a mock
    @Mock
    ResourceServiceImp resourceService;

    @Mock
    Tag tag;


    // ----------------------------------------- printFieldsAndValues --------------------------------

    // To test the printFieldsAndValues method when an exist metadata field
    @Test
    void printFieldsAndValues_withValidValue() throws Exception {

        // Given
        when(tag.getFirst(FieldKey.ARTIST)).thenReturn("Queen");

        // When
        List<Map<String, String>> result =
                ReflectionTestUtils.invokeMethod(audioService, "printFieldsAndValues", tag);

        // Then
        assertThat(result)
                .anySatisfy(entry -> {
                    assertThat(entry.get("name")).isEqualTo("ARTIST");
                    assertThat(entry.get("value")).isEqualTo("Queen");
                });
    }

    // To test the printFieldsAndValues method when an exist metadata field
    @Test
    void printFieldsAndValues_withEmptyValue() throws Exception {

        // Given
        when(tag.getFirst(FieldKey.ARTIST)).thenReturn("");

        // When
        List<Map<String, String>> result =
                ReflectionTestUtils.invokeMethod(audioService, "printFieldsAndValues", tag);

        // Then
        assertThat(result).isEmpty();
    }

    // To test the printFieldsAndValues method when the exception is thrown
    @Test
    void printFieldsAndValues_withException() throws Exception {

        // Given
        when(tag.getFirst(FieldKey.ALBUM)).thenThrow(new RuntimeException("error"));

        // When
        List<Map<String, String>> result =
                ReflectionTestUtils.invokeMethod(audioService, "printFieldsAndValues", tag);

        // Then
        // the list is empty because the exception doesn't allow to add new elements
        assertThat(result).isEmpty();
    }

    // ----------------------------------------- getAudioType --------------------------------

    // To test the getAudioType method is all ok
    @Test
    void getAudioType_SuccessFlow() throws Exception {

        // Given
        MockMultipartFile file = new MockMultipartFile(
                "audio", "audio.mp3", "audio/mpeg", "dummy data".getBytes()
        );

        AudioFile audioFile = mock(AudioFile.class);
        AudioHeader header = mock(AudioHeader.class);
        when(header.getFormat()).thenReturn("MP3");
        when(audioFile.getAudioHeader()).thenReturn(header);

        try (MockedStatic<AudioFileIO> mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenReturn(audioFile);

            // When
            String result = audioService.getAudioType(file);

            // Then
            assertEquals(".mp3", result);
        }
    }


    // To test the getAudioType method when the exception is thrown
    @Test
    void getAudioType_WhenExceptionIsThrown() throws Exception {

        // Given
        MockMultipartFile file = new MockMultipartFile(
                "audio", "audio.mp3", "audio/mpeg", "dummy data".getBytes()
        );

        try (MockedStatic<AudioFileIO> mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenThrow(new RuntimeException("fail"));

            // When
            String result = audioService.getAudioType(file);

            // Then
            assertNotNull(result);
        }
    }

    // ----------------------------------------- saveNewAudioFile --------------------------------

    // To test the saveNewAudioFile method
    @Test
    void saveNewAudioFileTest() {

        // Given
        MockMultipartFile mp3File =
                new MockMultipartFile("file", "song.mp3", "audio/mpeg", new byte[120]);
        String uuid = "valid_uuid";
        doNothing().when(audioRepository).saveNewAudioFile(any(MultipartFile.class), anyString());

        // when
        audioService.saveNewAudioFile(mp3File, uuid);

        // then

        verify(audioRepository).saveNewAudioFile(any(MultipartFile.class), anyString());
    }

    // ----------------------------------------- saveNewCoverArt --------------------------------

    // To test the saveNewCoverArt method
    @Test
    void saveNewCoverArtTest() {

        // Given
        MockMultipartFile imageFile = new MockMultipartFile("file", "cover.jpg", "image/jpeg", new byte[256]);
        String uuid = "valid_uuid";
        doNothing().when(imageRepository).saveNewCoverArt(any(MultipartFile.class), anyString());

        // when
        audioService.saveNewCoverArt(imageFile, uuid);

        // then

        verify(imageRepository).saveNewCoverArt(any(MultipartFile.class), anyString());
    }

    // ----------------------------------------- extractMetadata --------------------------------

    // To test the extractMetadata method when the extraction is ok
    @Test
    void extractMetadata_shouldReturnMetadataResponse() throws Exception {

        // Given
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "song.mp3",
                "audio/mpeg",
                "fake-content".getBytes()
        );

        Tag mockTag = mock(Tag.class);
        when(mockTag.getFirst(FieldKey.TITLE)).thenReturn("Fake Title");
        when(mockTag.getFirst(FieldKey.ARTIST)).thenReturn("Fake Artist");
        when(mockTag.getFirst(FieldKey.ALBUM)).thenReturn("Fake Album");
        when(mockTag.getFirst(FieldKey.YEAR)).thenReturn("2025");
        when(mockTag.getFirst(FieldKey.GENRE)).thenReturn("Rock");
        when(mockTag.getFirst(FieldKey.TRACK)).thenReturn("1");
        when(mockTag.getFirst(FieldKey.LYRICS)).thenReturn("Fake Lyrics");

        AudioFile mockAudioFile = mock(AudioFile.class);
        when(mockAudioFile.getTag()).thenReturn(mockTag);

        try (var mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenReturn(mockAudioFile);

            when(imageRepository.saveCoverArt(eq(mockTag), anyString())).thenReturn("http://fake.url/cover.jpg");

            // When
            AudioMetadataResponseDTO result = audioService.extractMetadata(mockFile);

            // Then
            assertNotNull(result);
            assertEquals("Fake Title", result.getTitle());
            assertEquals("Fake Artist", result.getArtist());
            assertEquals("Fake Album", result.getAlbum());
            assertEquals("2025", result.getYear());
            assertEquals("Rock", result.getGenre());
            assertEquals("1", result.getTrackNumber());
            assertEquals("Fake Lyrics", result.getLyrics());
            assertNotNull(result.getUuid());
            assertEquals(".mp3", result.getExtension());
            assertEquals("http://fake.url/cover.jpg", result.getCoverArt());

            verify(audioRepository).saveNewAudioFile(eq(mockFile), anyString());
            verify(resourceService).save(anyString());
        }
    }

    // To test the extractMetadata method when in the method throws the CannotReadException exception
    @Test
    void extractMetadata_shouldThrowCannotReadException() throws Exception {

        // Given
        MockMultipartFile mockFile = new MockMultipartFile("file", "song.mp3", "audio/mpeg", "fake".getBytes());

        try (MockedStatic<AudioFileIO> mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenThrow(new CannotReadException("cannot read"));

            // When
            AudioProcessingException ex = assertThrows(AudioProcessingException.class,
                    () -> audioService.extractMetadata(mockFile));

            // Then
            assertEquals("Audio format does not support.", ex.getMessage());
        }
    }

    // To test the extractMetadata method when in the method throws the IOException exception
    @Test
    void extractMetadata_shouldThrowIOException() throws Exception {

        // Given
        MockMultipartFile mockFile = mock(MockMultipartFile.class);
        when(mockFile.getInputStream()).thenThrow(new IOException("io error"));

        // When
        AudioProcessingException ex = assertThrows(AudioProcessingException.class,
                () -> audioService.extractMetadata(mockFile));

        // Then
        assertEquals("Error when read the file", ex.getMessage());
    }

    // To test the extractMetadata method when in the method throws the InvalidAudioFrameException exception
    @Test
    void extractMetadata_shouldThrowInvalidAudioFrameException() throws Exception {

        // Given
        MockMultipartFile mockFile = new MockMultipartFile("file", "song.mp3", "audio/mpeg", "fake".getBytes());

        try (MockedStatic<AudioFileIO> mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenThrow(new InvalidAudioFrameException("invalid frame"));

            // When
            AudioProcessingException ex = assertThrows(AudioProcessingException.class,
                    () -> audioService.extractMetadata(mockFile));

            // Then
            assertEquals("Corrupted audio file", ex.getMessage());
        }
    }

    // To test the extractMetadata method when in the method throws the FileSaveException exception
    @Test
    void extractMetadata_shouldThrowFileSaveException() throws Exception {

        // Given
        MockMultipartFile mockFile = new MockMultipartFile("file", "song.mp3", "audio/mpeg", "fake".getBytes());

        Tag mockTag = mock(Tag.class);
        AudioFile mockAudioFile = mock(AudioFile.class);
        when(mockAudioFile.getTag()).thenReturn(mockTag);

        try (MockedStatic<AudioFileIO> mocked = mockStatic(AudioFileIO.class)) {
            mocked.when(() -> AudioFileIO.read(any())).thenReturn(mockAudioFile);
            doThrow(new FileSaveException("save error", null)).when(audioRepository).saveNewAudioFile(any(), anyString());

            // When
            AudioProcessingException ex = assertThrows(AudioProcessingException.class,
                    () -> audioService.extractMetadata(mockFile));

            // Then
            assertEquals("Error saving audio file", ex.getMessage());
        }
    }

    // To test the extractMetadata method when in the method throws the Tag exception
    @Test
    void extractMetadata_shouldThrowTagException() throws Exception {

        // Given
        MockMultipartFile file = new MockMultipartFile("file", "test.mp3", "audio/mpeg", new byte[10]);

        try (var mockedAudioFileIO = mockStatic(AudioFileIO.class)) {
            mockedAudioFileIO.when(() -> AudioFileIO.read(any()))
                    .thenThrow(new TagException("metadata corrupted"));

            // When and Then
            assertThatThrownBy(() -> audioService.extractMetadata(file))
                    .isInstanceOf(AudioProcessingException.class)
                    .hasMessageContaining("The file's metadata is corrupted or incomplete");
        }
    }

    // To test the extractMetadata method when in the method throws the generic exception
    @Test
    void extractMetadata_shouldThrowGenericException() throws Exception {

        // Given
        MockMultipartFile file = new MockMultipartFile("file", "test.mp3", "audio/mpeg", new byte[10]);

        AudioServiceImp spyService = spy(audioService);
        doThrow(new RuntimeException("unexpected error")).when(spyService).getAudioType(file);

        // When and then
        assertThatThrownBy(() -> spyService.extractMetadata(file))
                .isInstanceOf(AudioProcessingException.class)
                .hasMessageContaining("Internal error while processing metadata");
    }

    // ----------------------------------------- downloadFile --------------------------------

    // To test the downloadFile method when the file was found
    @Test
    void testDownloadFile_FileExists() {

        // Given
        String uuid = "1234";
        File mockFile = mock(File.class);
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.of(mockFile));

        // When
        Resource resource = audioService.downloadFile(uuid);

        // Then
        assertNotNull(resource);
        assertInstanceOf(FileSystemResource.class, resource);
        assertEquals(mockFile, ((FileSystemResource) resource).getFile());

        verify(audioRepository, times(1)).findFileByUuid(uuid);
    }

    // To test the downloadFile method when the file was not found
    @Test
    void testDownloadFile_FileNotFound() {

        // Given
        String uuid = "5678";
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.empty());

        // When
        assertThrows(FileNotFound.class, () -> audioService.downloadFile(uuid));

        // Then
        verify(audioRepository, times(1)).findFileByUuid(uuid);
    }

    // ----------------------------------------- deleteAllFilesByUuid --------------------------------

    @Test
    void testDeleteAllFilesByUuid() {

        // Given
        String uuid = "1234";

        // When
        audioService.deleteAllFilesByUuid(uuid);

        // Then
        verify(audioRepository, times(1)).deleteAudioByUuid(uuid);
        verify(imageRepository, times(1)).deleteImageByUuid(uuid + "_image");
        verify(imageRepository, times(1)).deleteImageByUuid(uuid + "new_image");
    }


    // ----------------------------------------- changeMetadata --------------------------------

    // To test the changeMetadata method when the changeMetadata is success
    // and the new cover art was not found
    @Test
    void changeMetadata_SuccessfulUpdate_AndWithNewCoverArt_ImageFound(@TempDir Path tempDir) throws Exception {

        // Given
        String uuid = "1234";
        String extension = ".mp3";
        AudioMetadataRequestDTO request = new AudioMetadataRequestDTO();
        request.setTitle("New Title");
        request.setArtist("New Artist");
        request.setAlbum("New Album");
        request.setYear("2025");
        request.setGenre("Pop");
        request.setTrackNumber("1");
        request.setLyrics("New Lyrics");

        File originalFile = Files.createTempFile(tempDir, "original_", ".mp3").toFile();
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.of(originalFile));
        when(imageRepository.findImageByUuid(uuid + "new_image")).thenReturn(Optional.empty());

        AudioFile mockedAudioFile = mock(AudioFile.class);
        Tag mockedTag = mock(Tag.class);

        try (var audioFileMockedStatic = mockStatic(AudioFileIO.class)) {
            audioFileMockedStatic.when(() -> AudioFileIO.read(any(File.class))).thenReturn(mockedAudioFile);
            when(mockedAudioFile.getTag()).thenReturn(mockedTag);

            when(mockedTag.getFirst(FieldKey.TITLE)).thenReturn("New Title");
            when(mockedTag.getFirst(FieldKey.ARTIST)).thenReturn("New Artist");
            when(mockedTag.getFirst(FieldKey.ALBUM)).thenReturn("New Album");
            when(mockedTag.getFirst(FieldKey.YEAR)).thenReturn("2025");
            when(mockedTag.getFirst(FieldKey.GENRE)).thenReturn("Pop");
            when(mockedTag.getFirst(FieldKey.TRACK)).thenReturn("1");
            when(mockedTag.getFirst(FieldKey.LYRICS)).thenReturn("New Lyrics");

            // When
            AudioMetadataResponseDTO response = audioService.changeMetadata(request, extension, uuid, true, true);

            // Assert
            verify(mockedTag).setField(FieldKey.TITLE, "New Title");
            verify(mockedTag).setField(FieldKey.ARTIST, "New Artist");
            verify(mockedTag).setField(FieldKey.ALBUM, "New Album");
            verify(mockedTag).setField(FieldKey.YEAR, "2025");
            verify(mockedTag).setField(FieldKey.GENRE, "Pop");
            verify(mockedTag).setField(FieldKey.TRACK, "1");
            verify(mockedTag).setField(FieldKey.LYRICS, "New Lyrics");
            verify(mockedAudioFile).commit();

            assertEquals("New Title", response.getTitle());
            assertEquals("New Artist", response.getArtist());
            assertEquals("New Album", response.getAlbum());
            assertEquals("2025", response.getYear());
            assertEquals("Pop", response.getGenre());
            assertEquals("1", response.getTrackNumber());
            assertEquals("New Lyrics", response.getLyrics());
            assertEquals(extension, response.getExtension());
        }
    }

    // To test the changeMetadata method when the changeMetadata is success
    // and the new cover art was found
    @Test
    void changeMetadata_SuccessfulUpdate_AndWithNewCoverArt_ImageNotFound(@TempDir Path tempDir) throws Exception {

        // Given
        String uuid = "1234";
        String extension = ".mp3";
        AudioMetadataRequestDTO request = new AudioMetadataRequestDTO();
        request.setTitle("New Title");
        request.setArtist("New Artist");
        request.setAlbum("New Album");
        request.setYear("2025");
        request.setGenre("Pop");
        request.setTrackNumber("1");
        request.setLyrics("New Lyrics");

        File originalFile = Files.createTempFile(tempDir, "original_", ".mp3").toFile();

        File imageFile = mock(File.class);
        when(imageFile.getPath()).thenReturn("C:/temp/cover.png");

        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.of(originalFile));
        when(imageRepository.findImageByUuid(uuid + "new_image")).thenReturn(Optional.of(imageFile));

        AudioFile mockedAudioFile = mock(AudioFile.class);
        Tag mockedTag = mock(Tag.class);
        when(mockedAudioFile.getTag()).thenReturn(mockedTag);

        Artwork fakeArtwork = mock(Artwork.class);

        try (var audioFileMockedStatic = mockStatic(AudioFileIO.class);
            var artworkMockedStatic = mockStatic(Artwork.class)) {

            audioFileMockedStatic.when(() -> AudioFileIO.read(any(File.class))).thenReturn(mockedAudioFile);

            artworkMockedStatic.when(() -> Artwork.createArtworkFromFile(any(File.class)))
                    .thenReturn(fakeArtwork);

            when(mockedTag.getFirst(FieldKey.TITLE)).thenReturn("New Title");
            when(mockedTag.getFirst(FieldKey.ARTIST)).thenReturn("New Artist");
            when(mockedTag.getFirst(FieldKey.ALBUM)).thenReturn("New Album");
            when(mockedTag.getFirst(FieldKey.YEAR)).thenReturn("2025");
            when(mockedTag.getFirst(FieldKey.GENRE)).thenReturn("Pop");
            when(mockedTag.getFirst(FieldKey.TRACK)).thenReturn("1");
            when(mockedTag.getFirst(FieldKey.LYRICS)).thenReturn("New Lyrics");

            // When
            AudioMetadataResponseDTO response = audioService.changeMetadata(request, extension, uuid, true, true);

            // Then
            verify(mockedTag).setField(FieldKey.TITLE, "New Title");
            verify(mockedTag).setField(FieldKey.ARTIST, "New Artist");
            verify(mockedTag).setField(FieldKey.ALBUM, "New Album");
            verify(mockedTag).setField(FieldKey.YEAR, "2025");
            verify(mockedTag).setField(FieldKey.GENRE, "Pop");
            verify(mockedTag).setField(FieldKey.TRACK, "1");
            verify(mockedTag).setField(FieldKey.LYRICS, "New Lyrics");

            verify(mockedTag).setField(fakeArtwork);

            verify(mockedAudioFile).commit();

            assertEquals("New Title", response.getTitle());
            assertEquals("New Artist", response.getArtist());
            assertEquals("New Album", response.getAlbum());
            assertEquals("2025", response.getYear());
            assertEquals("Pop", response.getGenre());
            assertEquals("1", response.getTrackNumber());
            assertEquals("New Lyrics", response.getLyrics());
            assertEquals(extension, response.getExtension());
            assertNotNull(response.getCoverArt());
            assertTrue(response.getCoverArt().contains("cover.png"));
        }
    }

    // To test the changeMetadata method when the file was not found
    @Test
    void changeMetadata_FileNotFound() {

        // Given
        String uuid = "1234";
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.empty());

        // When
        AudioProcessingException exception = assertThrows(AudioProcessingException.class,
                () -> audioService.changeMetadata(new AudioMetadataRequestDTO(), ".mp3", uuid, false, false));

        // Then
        assertEquals("The file was not found", exception.getMessage());
    }

    // To test the changeMetadata method when the CannotReadException Exception is thrown
    @Test
    void changeMetadata_AudioCorrupt() throws Exception {
        // Arrange
        String uuid = "1234";
        File originalFile = File.createTempFile("audio_", ".mp3");
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.of(originalFile));

        try (var audioFileMockedStatic = mockStatic(AudioFileIO.class)) {
            audioFileMockedStatic.when(() -> AudioFileIO.read(any(File.class)))
                    .thenThrow(new CannotReadException("Cannot read"));

            // Act & Assert
            AudioProcessingException exception = assertThrows(AudioProcessingException.class,
                    () -> audioService.changeMetadata(new AudioMetadataRequestDTO(), ".mp3", uuid, false, false));

            assertEquals("Audio file is corrupt or format not supported", exception.getMessage());
        }
    }

    // To test the changeMetadata method when the CannotReadException Exception is thrown
    @Test
    void changeMetadata_WhenIOExceptionOccurs_ShouldThrowAudioProcessingException() {

        // Given
        AudioMetadataRequestDTO request = new AudioMetadataRequestDTO(
                "Title", "Artist", "Album", "2023", "Genre", "1", "Lyrics"
        );
        String uuid = "test-uuid";
        String extension = ".mp3";

        File mockFile = mock(File.class);
        when(audioRepository.findFileByUuid(uuid))
                .thenReturn(Optional.of(mockFile));

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.createTempFile(anyString(), anyString()))
                    .thenThrow(new IOException("Simulated IO error"));

            // When
            AudioProcessingException exception = assertThrows(
                    AudioProcessingException.class,
                    () -> audioService.changeMetadata(request, extension, uuid, false, false)
            );

            // Then
            assertEquals("I/O error while processing file", exception.getMessage());
            assertInstanceOf(IOException.class, exception.getCause());
        }

        verify(audioRepository).findFileByUuid(uuid);
    }

    @Test
    void changeMetadata_RuntimeException_ThrowsAudioProcessingException(@TempDir Path tempDir) throws Exception {

        // Given
        String uuid = "1234";
        String extension = ".mp3";
        AudioMetadataRequestDTO request = new AudioMetadataRequestDTO();
        request.setTitle("Title");

        File originalFile = Files.createTempFile(tempDir, "original_", ".mp3").toFile();
        when(audioRepository.findFileByUuid(uuid)).thenReturn(Optional.of(originalFile));

        try (var audioFileMockedStatic = mockStatic(AudioFileIO.class)) {
            audioFileMockedStatic.when(() -> AudioFileIO.read(any(File.class)))
                    .thenThrow(new RuntimeException("Simulated runtime exception"));

            // When
            AudioProcessingException ex = assertThrows(AudioProcessingException.class,
                    () -> audioService.changeMetadata(request, extension, uuid, false, false));

            // Then
            assertEquals("Unexpected error while processing metadata", ex.getMessage());
            assertInstanceOf(RuntimeException.class, ex.getCause());
            assertEquals("Simulated runtime exception", ex.getCause().getMessage());
        }
    }

}
