package com.example.budgeting.infrastructure.rest;

import com.example.budgeting.infrastructure.ai.AiChatService;
import com.example.budgeting.infrastructure.ai.SpeechToTextService;
import com.example.budgeting.infrastructure.ai.TextToSpeechService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AiController.class)
@AutoConfigureMockMvc(addFilters = false)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SpeechToTextService speechToTextService;

    @MockitoBean
    private AiChatService aiChatService;

    @MockitoBean
    private TextToSpeechService textToSpeechService;

    @Test
    void shouldProcessChatMessage() throws Exception {
        when(aiChatService.processCommand("Qual meu saldo?")).thenReturn("Seu saldo é R$ 5000.00");

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("message", "Qual meu saldo?"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Qual meu saldo?"))
                .andExpect(jsonPath("$.response").value("Seu saldo é R$ 5000.00"));
    }

    @Test
    void shouldProcessVoiceCommand() throws Exception {
        MockMultipartFile audioFile = new MockMultipartFile(
                "audio",
                "audio.wav",
                "audio/wav",
                "fake audio content".getBytes()
        );

        when(speechToTextService.transcribe(any())).thenReturn("Criei uma transação");
        when(aiChatService.processCommand("Criei uma transação")).thenReturn("Transação criada com sucesso");
        when(textToSpeechService.synthesize("Transação criada com sucesso")).thenReturn(new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/ai/voice").file(audioFile))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.parseMediaType("audio/mpeg")));
    }
}
