package com.alejandro.audio_metadata_editor.services;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.repositories.AudioRepository;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;


@Service
public class AudioServiceImp implements AudioService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private AudioRepository audioRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ResourceService resourceService;


    // ---------------------------- AUXILIARY METHODS ----------------------------

    // To delete the temporal file
    private void cleanUp(Path tempFile) {
        if (tempFile != null) {
            try {
                Files.deleteIfExists(tempFile);
            } catch (Exception e) {
                logger.warn("Error cleaning temp file: {}", tempFile, e);
            }
        }
    }

    private String attemptFallbackDetection(MultipartFile file, Exception originalError) {
        try {
            // Try with a forced .tmp extension
            Path tempFile = Files.createTempFile("audio_", ".tmp");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            AudioFile audioFile = AudioFileIO.read(tempFile.toFile());
            AudioHeader header = audioFile.getAudioHeader();

            return header.getFormat();
        } catch (Exception e) {
            // Content type detection as a last resort
            return detectByContentType(file, originalError);
        }
    }

    private String detectByContentType(MultipartFile file, Exception originalError) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();

        if (contentType != null) {
            switch (contentType.toLowerCase()) {
                case "audio/mpeg": return "MP3";
                case "audio/flac": return "FLAC";
                case "audio/mp4": return "M4A";
            }
        }

        // Last resource: with the extension of filename
        if (filename != null) {
            String lower = filename.toLowerCase();
            if (lower.endsWith(".mp3")) return "MP3";
            if (lower.endsWith(".flac")) return "FLAC";
            if (lower.endsWith(".m4a")) return "M4A";
        }

        logger.warn("We use the last option: {}", originalError.getMessage());

        return "UNKNOWN";
    }

    private String detectFormatByMagicNumbers(MultipartFile file) {
        try {
            byte[] header = new byte[12];
            int bytesRead = file.getInputStream().read(header);
            file.getInputStream().close(); // Reset stream

            if (bytesRead < 4) return "The audio type is UNKNOWN";

            // Detection by magic numbers
            if (isMP3(header)) return "MP3";
            if (isFLAC(header)) return "FLAC";
            if (isM4A(header)) return "M4A";
            else return "The audio type is UNKNOWN";

        } catch (Exception e) {
            // Silently catch
        }
        return "The audio type is UNKNOWN";
    }

    // Detection methods by magic numbers
    private boolean isMP3(byte[] header) {
        return (header[0] == (byte) 0xFF && (header[1] & 0xE0) == 0xE0) || // Frame sync
                (header[0] == 'I' && header[1] == 'D' && header[2] == '3'); // ID3 tag
    }

    private boolean isFLAC(byte[] header) {
        return header[0] == 'f' && header[1] == 'L' && header[2] == 'a' && header[3] == 'C';
    }

    private boolean isM4A(byte[] header) {
        return header.length >= 8 &&
                header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p';
    }

    private String correctExtensionName(String extension) {

        return switch (extension) {
            case "MPEG-1 Layer 3", "MP3", "mp3" -> ".mp3";
            case "FLAC 16 bits", "FLAC", "flac" -> ".flac";
            case "M4A", "m4a" -> ".m4a";
            default -> extension;
        };
    }

    private List<Map<String, String>> printFieldsAndValues(Tag tag) {
        List<Map<String, String>> results = new ArrayList<>();

        for (FieldKey key : FieldKey.values()) {
            try {
                String value = tag.getFirst(key);
                if (value != null && !value.isEmpty()) {
                    results.add(Map.of("name", key.name(), "value", value));
                    logger.info("{}: {}", key.name(), value);
                }
            } catch (Exception e) {
                logger.warn("Cannot read the field: {}", key.name());
            }
        }

        return results;
    }

    // ---------------------------------------------------------------------

    // Determinate the audio type
    @Override
    public String getAudioType(MultipartFile file) {

        Path tempFile = null;
        String extension;
        try {
            extension = this.detectFormatByMagicNumbers(file);
            logger.info("detectFormatByMagicNumbers: {}", extension);

            tempFile = Files.createTempFile("audio_", extension);
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            AudioFile audioFile = AudioFileIO.read(tempFile.toFile());
            AudioHeader header = audioFile.getAudioHeader();

            String format = header.getFormat();
            return this.correctExtensionName(format);
        } catch (Exception e) {
            String format = attemptFallbackDetection(file, e);
            logger.info("attemptFallbackDetection: {}", format);
            return this.correctExtensionName(format);
        } finally {
            cleanUp(tempFile);
        }
    }

    @Override
    public void saveNewAudioFile(MultipartFile file, String uuid) {
        audioRepository.saveNewAudioFile(file, uuid);
    }

    @Override
    public void saveNewCoverArt(MultipartFile file, String uuid) {
        imageRepository.saveNewCoverArt(file, uuid);
    }

    // Extract the metadata of the audio file
    @Override
    public AudioMetadataResponseDTO extractMetadata(MultipartFile file)  {

        Path tempFile = null;
        try {
            String audioType = this.getAudioType(file);
            String correctFormat = this.correctExtensionName(audioType);

            logger.info("audioType: {}", audioType);

            tempFile = Files.createTempFile("audio_", correctFormat);

            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            AudioFile audioFile = AudioFileIO.read(tempFile.toFile());
            Tag tag = audioFile.getTag();

            String uuid = UUID.randomUUID().toString();
            String coverArtUrl = imageRepository.saveCoverArt(tag, uuid);
            AudioMetadataResponseDTO audioMetadataResponseDTO = new AudioMetadataResponseDTO();

            audioMetadataResponseDTO.setTitle(tag.getFirst(FieldKey.TITLE));
            audioMetadataResponseDTO.setArtist(tag.getFirst(FieldKey.ARTIST));
            audioMetadataResponseDTO.setAlbum(tag.getFirst(FieldKey.ALBUM));
            audioMetadataResponseDTO.setYear(tag.getFirst(FieldKey.YEAR));
            audioMetadataResponseDTO.setGenre(tag.getFirst(FieldKey.GENRE));
            audioMetadataResponseDTO.setTrackNumber(tag.getFirst(FieldKey.TRACK));
            audioMetadataResponseDTO.setLyrics(tag.getFirst(FieldKey.LYRICS));
            audioMetadataResponseDTO.setUuid(uuid);
            audioMetadataResponseDTO.setExtension(correctFormat);
            audioMetadataResponseDTO.setCoverArt(coverArtUrl);

            printFieldsAndValues(tag);

            audioRepository.saveNewAudioFile(file, uuid);
            resourceService.save(uuid); // after loading the audio file, register the name of that file

            return audioMetadataResponseDTO;
        } catch (CannotReadException e) {
            logger.error("Cannot read the audio file: {}", e.getMessage());
            throw new AudioProcessingException("Audio format does not support.", e);
        } catch (IOException e) {
            logger.error("I/O error while processing the file.: {}", e.getMessage());
            throw new AudioProcessingException("Error when read the file", e);
        } catch (TagException e) {
            logger.warn("Corrupted or incomplete metadata: {}", e.getMessage());
            throw new AudioProcessingException("The file's metadata is corrupted or incomplete", e);
        } catch (InvalidAudioFrameException e) {
            logger.error("Invalid audio frame: {}", e.getMessage());
            throw new AudioProcessingException("Corrupted audio file", e);
        } catch (FileSaveException e) {
            logger.error("Error saving audio file: {}", e.getMessage());
            throw new AudioProcessingException("Error saving audio file", e);
        } catch (Exception e) {
            logger.error("Unexpected error while extracting metadata: {}", e.getMessage(), e);
            throw new AudioProcessingException("Internal error while processing metadata", e);
        } finally {
            cleanUp(tempFile);
        }
    }

    // Change the metadata of the audio file
    @Override
    public AudioMetadataResponseDTO changeMetadata(AudioMetadataRequestDTO updateMetadata, String extension, String uuid, boolean isLyrics, boolean isNewCoverArt)  {

        Path tempFile = null;
        try {
            Optional<File> fileOptional = audioRepository.findFileByUuid(uuid);
            File file = fileOptional.orElseThrow();

            tempFile = Files.createTempFile("audio_", extension);

            Files.copy(file.toPath(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            AudioFile audioFile = AudioFileIO.read(tempFile.toFile());
            Tag tag = audioFile.getTag();

            // Set the new metadata
            tag.setField(FieldKey.TITLE, updateMetadata.getTitle());
            tag.setField(FieldKey.ARTIST, updateMetadata.getArtist());
            tag.setField(FieldKey.ALBUM, updateMetadata.getAlbum());
            tag.setField(FieldKey.YEAR, updateMetadata.getYear());
            tag.setField(FieldKey.GENRE, updateMetadata.getGenre());
            tag.setField(FieldKey.TRACK, updateMetadata.getTrackNumber());

            // Set the new lyrics only if the user wants to change them
            String newLyrics = updateMetadata.getLyrics();
            if (isLyrics && newLyrics != null && !newLyrics.trim().isEmpty()) {
                tag.setField(FieldKey.LYRICS, updateMetadata.getLyrics());
            }

            // Set the new cover art only if the user wants to change them
            String urlCoverArt = null;
            if (isNewCoverArt) {
                Optional<File> imageFileOptional = imageRepository.findImageByUuid(uuid + "new_image");

                if( imageFileOptional.isPresent() ) {
                    File imageFile = imageFileOptional.get();
                    Artwork artwork = Artwork.createArtworkFromFile(imageFile);
                    tag.setField(artwork);
                    logger.info("the new cover art was set successfully");

                    urlCoverArt = imageFile.getPath().replace("\\", "/");
                } else {
                    logger.error("the new cover art was not found");
                }
            }

            audioFile.commit(); // save the changes
            audioRepository.overwriteOriginalFile(tempFile, file);

            // Extract the new Metadata
            AudioMetadataResponseDTO audioMetadataResponseDTO = new AudioMetadataResponseDTO();

            audioMetadataResponseDTO.setTitle(tag.getFirst(FieldKey.TITLE));
            audioMetadataResponseDTO.setArtist(tag.getFirst(FieldKey.ARTIST));
            audioMetadataResponseDTO.setAlbum(tag.getFirst(FieldKey.ALBUM));
            audioMetadataResponseDTO.setYear(tag.getFirst(FieldKey.YEAR));
            audioMetadataResponseDTO.setGenre(tag.getFirst(FieldKey.GENRE));
            audioMetadataResponseDTO.setTrackNumber(tag.getFirst(FieldKey.TRACK));
            audioMetadataResponseDTO.setLyrics(tag.getFirst(FieldKey.LYRICS));
            audioMetadataResponseDTO.setExtension(extension);
            audioMetadataResponseDTO.setCoverArt(urlCoverArt);

            printFieldsAndValues(tag);

            return audioMetadataResponseDTO;
        } catch (IOException e) {
            throw new AudioProcessingException("I/O error while processing file", e);
        } catch (CannotReadException | TagException | InvalidAudioFrameException e) {
            throw new AudioProcessingException("Audio file is corrupt or format not supported", e);
        } catch (NoSuchElementException e) {
            throw new AudioProcessingException("The file was not found", e);
        } catch (Exception e) {
            throw new AudioProcessingException("Unexpected error while processing metadata", e);
        } finally {
            cleanUp(tempFile);
        }
    }

    @Override
    public Resource downloadFile(String uuid) {
        Optional<File> fileOptional = audioRepository.findFileByUuid(uuid);
        File file = fileOptional.orElseThrow(() -> new FileNotFound("The file was not found in the storage"));

        return new FileSystemResource(file);
    }

    @Override
    public void deleteAllFilesByUuid(String uuid) {
        audioRepository.deleteAudioByUuid(uuid);
        imageRepository.deleteImageByUuid(uuid + "_image");
        imageRepository.deleteImageByUuid(uuid + "new_image");
    }

}
