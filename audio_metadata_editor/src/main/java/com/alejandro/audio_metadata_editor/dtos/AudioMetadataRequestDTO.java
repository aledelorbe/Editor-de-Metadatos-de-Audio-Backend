package com.alejandro.audio_metadata_editor.dtos;


public class AudioMetadataRequestDTO {

    private String artist;
    private String title;
    private String trackNumber;
    private String album;
    private String year;
    private String genre;
    private String lyrics;

    public AudioMetadataRequestDTO() {
    }

    public AudioMetadataRequestDTO(String artist, String title, String trackNumber, String album, String year, String genre, String lyrics) {
        this.artist = artist;
        this.title = title;
        this.trackNumber = trackNumber;
        this.album = album;
        this.year = year;
        this.genre = genre;
        this.lyrics = lyrics;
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

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

}
