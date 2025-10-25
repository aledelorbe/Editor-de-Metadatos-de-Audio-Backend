package com.alejandro.audio_metadata_editor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@EnableAspectJAutoProxy
public class AudioMetadataEditorApplication {

	public static void main(String[] args) {
		SpringApplication.run(AudioMetadataEditorApplication.class, args);
	}

}
