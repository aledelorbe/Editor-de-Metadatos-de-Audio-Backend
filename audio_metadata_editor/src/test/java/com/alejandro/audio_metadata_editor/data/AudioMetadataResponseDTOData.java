package com.alejandro.audio_metadata_editor.data;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataResponseDTO;


// The class that contains the data to be mocked in the service and controller methods
public class AudioMetadataResponseDTOData {

    public static AudioMetadataResponseDTO createAudioMetadata001() {
        return new AudioMetadataResponseDTO("Enjambre",
                "Elemento",
                "Huespedes del orbe",
                "09",
                "2012",
                "Indie Rock",
                "uuid_123",
                "yo me alejo pero no....",
                ".mp3",
                "url_123"
        );
    }

    public static AudioMetadataResponseDTO createAudioMetadata002() {
        return new AudioMetadataResponseDTO(
                "Red Hot Chili Peppers",
                "Californication",
                "Californication",
                "05",
                "1999",
                "Funk Rock",
                "uuid_red_001",
                "Psychic spies from China try to steal your mind's elation",
                ".mp3",
                "url_red_001"
        );
    }

    public static AudioMetadataResponseDTO createAudioMetadata003() {
        return new AudioMetadataResponseDTO(
                "Odisseo",
                "Travesía",
                "Caminos",
                "03",
                "2018",
                "Rock Alternativo",
                "uuid_odisseo_001",
                "Atravesando mares y cielos buscando nuestro lugar",
                ".mp3",
                "url_odisseo_001"
        );
    }

    public static AudioMetadataResponseDTO createAudioMetadata004() {
        return new AudioMetadataResponseDTO(
                "Los Vaguens",
                "Noches de verano",
                "Verano Infinito",
                "07",
                "2020",
                "Indie Pop",
                "uuid_vaguens_001",
                "Bajo la luna, los recuerdos nos guían",
                ".mp3",
                "url_vaguens_001"
        );
    }

}
