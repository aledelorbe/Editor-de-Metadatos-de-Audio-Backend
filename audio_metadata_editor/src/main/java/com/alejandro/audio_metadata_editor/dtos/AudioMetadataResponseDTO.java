package com.alejandro.audio_metadata_editor.dtos;

public class AudioMetadataResponseDTO {

    private String artist;
    private String title;
    private String trackNumber;
    private String album;
    private String year;
    private String genre;
    private String lyrics;
    private String uuid;
    private String extension;
    private String coverArt;

    public AudioMetadataResponseDTO() {
    }

    public AudioMetadataResponseDTO(String artist, String title, String album, String trackNumber, String year, String genre, String uuid, String lyrics, String extension, String coverArt) {
        this.artist = artist;
        this.title = title;
        this.album = album;
        this.trackNumber = trackNumber;
        this.year = year;
        this.genre = genre;
        this.uuid = uuid;
        this.lyrics = lyrics;
        this.extension = extension;
        this.coverArt = coverArt;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTrackNumber() {
        return trackNumber;
    }

    public void setTrackNumber(String trackNumber) {
        this.trackNumber = trackNumber;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getCoverArt() {
        return coverArt;
    }

    public void setCoverArt(String coverArt) {
        this.coverArt = coverArt;
    }
}
