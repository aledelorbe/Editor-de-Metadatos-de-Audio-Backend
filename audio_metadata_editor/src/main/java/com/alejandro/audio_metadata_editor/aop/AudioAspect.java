package com.alejandro.audio_metadata_editor.aop;

import com.alejandro.audio_metadata_editor.dtos.AudioMetadataRequestDTO;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.aspectj.lang.JoinPoint;


@Aspect
@Component
public class AudioAspect {

    private static final Logger logger = LoggerFactory.getLogger(AudioAspect.class);

    // To create advice that intercepts the method 'changeMetadata' for the audio entity
    @Before("execution( * com.alejandro.audio_metadata_editor.services.AudioServiceImp.changeMetadata(..))")
    public void trimBefore(JoinPoint joinPoint) {

        logger.info("Aspect executing before the method changeMetadata() ------------------------");

        Object[] args = joinPoint.getArgs(); // Get the argument of the method to be intercepted
        AudioMetadataRequestDTO audioBefore = (AudioMetadataRequestDTO) args[0]; // Cast the argument to type Audio

        audioBefore.setTitle(audioBefore.getTitle().trim());
        audioBefore.setArtist(audioBefore.getArtist().trim());
        audioBefore.setAlbum(audioBefore.getAlbum().trim());
        audioBefore.setYear(audioBefore.getYear().trim());
        audioBefore.setGenre(audioBefore.getGenre().trim());
        audioBefore.setTrackNumber(audioBefore.getTrackNumber().trim());
        audioBefore.setLyrics(audioBefore.getLyrics() != null ? audioBefore.getLyrics().trim() : null);
    }

}
