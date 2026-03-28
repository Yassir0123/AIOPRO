package com.lve.lve.Services;

import com.lve.lve.Dto.ai.ChatMessage;
import com.lve.lve.Dto.ai.OpenAiRequest;
import com.lve.lve.Dto.ai.OpenAiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiService {

    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    private final String apiModel;

    public AiService(RestTemplate restTemplate,
                     @Value("${ai.api.url}") String apiUrl,
                     @Value("${ai.api.key}") String apiKey,
                     @Value("${ai.api.model}") String apiModel) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.apiModel = apiModel;
    }

    public String generateChatResponse(List<ChatMessage> incomingHistory) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        List<ChatMessage> messages = new ArrayList<>();
        
        // Ensure system prompt is the very first message
        boolean hasSystemPrompt = incomingHistory != null && 
                                  !incomingHistory.isEmpty() && 
                                  "system".equals(incomingHistory.get(0).getRole());
                                  
        if (!hasSystemPrompt) {
             messages.add(new ChatMessage("system", "You are an intelligent AI assistant. Be helpful, concise, and friendly. Treat the context provided as recent history of the conversation to answer contextually."));
        }
        
        if (incomingHistory != null) {
            messages.addAll(incomingHistory);
        }

        OpenAiRequest aiRequest = new OpenAiRequest(apiModel, messages, 0.7);

        HttpEntity<OpenAiRequest> entity = new HttpEntity<>(aiRequest, headers);

        try {
            ResponseEntity<OpenAiResponse> response = restTemplate.postForEntity(apiUrl, entity, OpenAiResponse.class);
            if (response.getBody() != null && response.getBody().getChoices() != null && !response.getBody().getChoices().isEmpty()) {
                return response.getBody().getChoices().get(0).getMessage().getContent();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Sorry, I had trouble connecting to the AI API. " + e.getMessage();
        }

        return "Sorry, no response generated.";
    }
}
