package com.example.budgeting.infrastructure.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class SpeechToTextService {
    private static final Logger log = LoggerFactory.getLogger(SpeechToTextService.class);
    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public SpeechToTextService(OpenAiAudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribe(MultipartFile audioFile) throws IOException {
        log.info("Transcrevendo arquivo de áudio: {}", audioFile.getOriginalFilename());
        
        ByteArrayResource resource = new ByteArrayResource(audioFile.getBytes()) {
            @Override
            public String getFilename() {
                return audioFile.getOriginalFilename();
            }
        };

        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(resource);
        var response = transcriptionModel.call(prompt);
        
        String transcription = response.getResult().getOutput();
        log.info("Transcrição: {}", transcription);
        
        return transcription;
    }
}
