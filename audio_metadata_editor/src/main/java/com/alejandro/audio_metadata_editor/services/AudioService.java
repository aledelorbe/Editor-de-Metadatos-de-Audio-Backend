package com.alejandro.audio_metadata_editor.services;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;


public interface AudioService {

    // Declaration of methods to use in 'serviceImp' file

    String getAudioType(MultipartFile file);

    void saveNewAudioFile(MultipartFile file, String uuid);

    void saveNewCoverArt(MultipartFile file, String uuid);

    AudioMetadataResponseDTO extractMetadata(MultipartFile file);

    AudioMetadataResponseDTO changeMetadata(AudioMetadataRequestDTO updateMetadata, String extension, String uuid, boolean isLyrics, boolean isNewCoverArt);

    Resource downloadFile(String uuid);

    void deleteAllFilesByUuid(String uuid);

}
