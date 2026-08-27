package com.example.budgeting.infrastructure.rest;

import com.example.budgeting.infrastructure.ai.AiChatService;
import com.example.budgeting.infrastructure.ai.SpeechToTextService;
import com.example.budgeting.infrastructure.ai.TextToSpeechService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final SpeechToTextService speechToTextService;
    private final AiChatService aiChatService;
    private final TextToSpeechService textToSpeechService;

    public AiController(SpeechToTextService speechToTextService,
                       AiChatService aiChatService,
                       TextToSpeechService textToSpeechService) {
        this.speechToTextService = speechToTextService;
        this.aiChatService = aiChatService;
        this.textToSpeechService = textToSpeechService;
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> processVoice(@RequestParam("audio") MultipartFile audioFile) throws IOException {
        // 1. Transcrever áudio em texto
        String transcription = speechToTextService.transcribe(audioFile);
        
        // 2. Processar comando com IA
        String aiResponse = aiChatService.processCommand(transcription);
        
        // 3. Converter resposta em áudio
        byte[] audioResponse = textToSpeechService.synthesize(aiResponse);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audioResponse);
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = aiChatService.processCommand(message);
        return ResponseEntity.ok(Map.of(
                "message", message,
                "response", response
        ));
    }
}
