package com.alejandro.audio_metadata_editor.controllers;

import com.alejandro.audio_metadata_editor.dtos.ErrorMessageDTO;
import com.alejandro.audio_metadata_editor.utils.exceptions.AudioProcessingException;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileNotFound;
import com.alejandro.audio_metadata_editor.utils.exceptions.FileNotProvidedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;


// This class is used to handle when an exception is fired
@RestControllerAdvice
public class ExceptionController {

    // To handle when a user uploads a file that is too large
    @ExceptionHandler({ MaxUploadSizeExceededException.class })
    public ResponseEntity<ErrorMessageDTO> MaxUploadSizeExceeded(Exception e) {

        String errorMessage;
        errorMessage = "Error! File is too large. Límit: 50MB.";

        ErrorMessageDTO error = new ErrorMessageDTO();
        error.setDateTime(LocalDateTime.now());
        error.setError(errorMessage);
        error.setMessage(e.getMessage());
        error.setStatus(HttpStatus.CONFLICT.value());

        return ResponseEntity.internalServerError().body(error);
    }

    // To handle any exceptions that may occur during audio file analysis
    @ExceptionHandler(AudioProcessingException.class)
    public ResponseEntity<ErrorMessageDTO> handleAudioProcessingException(AudioProcessingException ex) {

        ErrorMessageDTO error = new ErrorMessageDTO();
        error.setDateTime(LocalDateTime.now());
        error.setError("Audio Processing Error");
        error.setMessage(ex.getMessage());
        error.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // To handle the exception when the user does not upload the file
    @ExceptionHandler(FileNotProvidedException.class)
    public ResponseEntity<ErrorMessageDTO> handleEmptyFileException(Exception ex) {

        ErrorMessageDTO error = new ErrorMessageDTO();
        error.setDateTime(LocalDateTime.now());
        error.setError("File Not Provided Exception");
        error.setMessage(ex.getMessage());
        error.setStatus(HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // To handle the exception when the audio file was not found in the storage to download
    @ExceptionHandler(FileNotFound.class)
    public ResponseEntity<ErrorMessageDTO> handleFileNotFoundException(Exception ex) {

        ErrorMessageDTO error = new ErrorMessageDTO();
        error.setDateTime(LocalDateTime.now());
        error.setError("File Not Found");
        error.setMessage(ex.getMessage());
        error.setStatus(HttpStatus.NOT_FOUND.value());

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

}
